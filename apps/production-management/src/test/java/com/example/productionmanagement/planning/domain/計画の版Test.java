package com.example.productionmanagement.planning.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 週の計画を確定する条件（US-17）。 */
class 計画の版Test {

    private static final 対象週 週 = new 対象週(LocalDate.of(2027, 1, 4));
    private static final LocalDateTime 日時 = LocalDateTime.of(2027, 1, 4, 10, 0);
    private static final Optional<計画の版> 初めて = Optional.empty();
    private static final 確定の証 証 = new 確定の証(日時, "admin");

    @ParameterizedTest
    @CsvSource({"2027-01-04", "2027-01-06", "2027-01-10"})
    void 対象週は_その日を含む月曜からの七日(LocalDate 日) {
        対象週 含む週 = new 対象週(日);

        assertThat(含む週).isEqualTo(週);
        assertThat(含む週.終了日()).isEqualTo("2027-01-10");
        assertThat(含む週.含む(LocalDate.of(2027, 1, 3))).isFalse();
        assertThat(含む週.含む(LocalDate.of(2027, 1, 4))).isTrue();
        assertThat(含む週.含む(LocalDate.of(2027, 1, 10))).isTrue();
        assertThat(含む週.含む(LocalDate.of(2027, 1, 11))).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"1999-12-31", "2100-01-01"})
    void けた違いの週は断る(LocalDate 日) {
        assertThatThrownBy(() -> new 対象週(日)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 最初の確定は第一版になり_対象週に入る工程だけが載る() {
        生産ロット 週をまたぐロット = 生産ロットの予定Test.予定したロット("2027-01-08", "2027-01-10", "2027-01-11");

        計画の版 版 = 計画の版.確定する(週, Optional.empty(), 一覧(週をまたぐロット), 証);

        assertThat(版.番号()).isEqualTo(new 版番号(週, 1));
        assertThat(版.確定日時()).isEqualTo(日時);
        assertThat(版.確定者()).isEqualTo("admin");
        assertThat(版.行().値()).extracting(行 -> 行.工順() + " " + 行.予定().予定日() + " " + 行.数量())
                .containsExactly("1 2027-01-08 100", "2 2027-01-10 100");
        assertThat(版.行().ロット数()).isEqualTo(1);
    }

    @Test
    void 中身が変わったら次の版になり_同じなら断る() {
        ロット一覧 最初 = 一覧(生産ロットの予定Test.予定したロット("2027-01-05", "2027-01-06", "2027-01-07"));
        計画の版 第一版 = 計画の版.確定する(週, Optional.empty(), 最初, 証);
        ロット一覧 後 = 一覧(生産ロットの予定Test.予定したロット("2027-01-05", "2027-01-06", "2027-01-08"));

        assertThat(計画の版.確定する(週, Optional.of(第一版), 後, 証).番号()).isEqualTo(new 版番号(週, 2));
        Optional<計画の版> 前の版 = Optional.of(第一版);
        assertThatThrownBy(() -> 計画の版.確定する(週, 前の版, 最初, 証))
                .isInstanceOf(業務ルール違反.class).hasMessage("前の版から変わっていません");
    }

    @Test
    void 予定のそろわないロットがあると_番号を出して断る() {
        ロット一覧 途中 = 一覧(生産ロットの予定Test.予定したロット("2027-01-05", "", ""));

        assertThatThrownBy(() -> 計画の版.確定する(週, 初めて, 途中, 証)).isInstanceOf(業務ルール違反.class)
                .hasMessage("予定日か設備が決まっていない工程があります: LT-20270104-001");
    }

    @Test
    void 週に予定のあるロットがなければ_断る() {
        ロット一覧 翌週のロット = 一覧(生産ロットの予定Test.予定したロット("2027-01-11", "2027-01-11", "2027-01-11"));

        assertThatThrownBy(() -> 計画の版.確定する(週, 初めて, 翌週のロット, 証))
                .isInstanceOf(業務ルール違反.class).hasMessage("この週に予定のあるロットがありません");
    }

    @Test
    void 計画のロットだけが指示済になる() {
        生産ロット 計画中 = 生産ロットの予定Test.計画中のロット();

        assertThat(一覧(計画中, 計画中.指示済にする()).計画中().値()).containsExactly(計画中);
        assertThat(計画中.指示済にする().状態()).isEqualTo(生産ロット状態.指示済);
    }

    private static ロット一覧 一覧(生産ロット... ロット) {
        return new ロット一覧(List.of(ロット));
    }
}
