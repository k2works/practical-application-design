package com.example.accounting.period.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 1 つの日付が、2 つの会計年度に入らないようにする（US-03）。 */
class 会計年度の一覧Test {

    private final 会計年度の一覧 年度 =
            new 会計年度の一覧(List.of(会計年度.始める(LocalDate.of(2027, 4, 1))));

    @ParameterizedTest
    @ValueSource(strings = {"2026-04-01", "2028-04-01"})
    void 前後に隣り合う年度は_重ならない(LocalDate 開始日) {
        会計年度 隣の年度 = 会計年度.始める(開始日);

        assertThatCode(() -> 年度.期間が重ならないことを確かめる(隣の年度)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-05-01", "2028-03-01"})
    void 一か月でも重なる年度は断る(LocalDate 開始日) {
        会計年度 重なる年度 = 会計年度.始める(開始日);

        assertThatThrownBy(() -> 年度.期間が重ならないことを確かめる(重なる年度))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("2028 年 3 月期と期間が重なります。開始日を直してください。");
    }

    @Test
    void 最後の年度の翌日から始まる年度は作れる() {
        会計年度 次の年度 = 会計年度.始める(LocalDate.of(2028, 4, 1));

        assertThatCode(() -> 年度.前の年度に続くことを確かめる(次の年度)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"2028-05-01", "2029-04-01", "2026-04-01"})
    void 最後の年度の翌日でない開始日は_その日を示して断る(LocalDate 開始日) {
        会計年度 離れた年度 = 会計年度.始める(開始日);

        assertThatThrownBy(() -> 年度.前の年度に続くことを確かめる(離れた年度))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("2028 年 3 月期に続くように、開始日は 2028-04-01 にしてください。");
    }

    @Test
    void 最初の年度は_どの月からでも作れる() {
        会計年度の一覧 なし = new 会計年度の一覧(List.of());

        assertThatCode(() -> なし.前の年度に続くことを確かめる(会計年度.始める(LocalDate.of(2027, 7, 1))))
                .doesNotThrowAnyException();
    }

    @Test
    void 同じ決算期は_保存のときに断るので_ここでは通す() {
        会計年度 同じ年度 = 会計年度.始める(LocalDate.of(2027, 4, 1));

        assertThatCode(() -> 年度.期間が重ならないことを確かめる(同じ年度)).doesNotThrowAnyException();
        assertThatCode(() -> 年度.前の年度に続くことを確かめる(同じ年度)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({
        "2027-04-30, 2027-05-31, true", "2027-05-01, 2027-05-31, false",
        "2027-03-01, 2027-04-01, true", "2027-03-01, 2027-03-31, false",
    })
    void 期間は両端の日を含めて重なりを判断する(LocalDate 開始日, LocalDate 終了日, boolean 重なる) {
        期間 四月 = new 期間(LocalDate.of(2027, 4, 1), LocalDate.of(2027, 4, 30));

        assertThat(四月.重なる(new 期間(開始日, 終了日))).isEqualTo(重なる);
    }

    @Test
    void 一日だけの期間を作れる() {
        LocalDate 初日 = LocalDate.of(2027, 4, 1);

        assertThat(new 期間(初日, 初日).終了日()).isEqualTo(初日);
    }
}
