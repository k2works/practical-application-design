package com.example.accounting.period.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.決算期;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** 締めの条件と、期間の状態の遷移（US-17）。 */
class 会計期間の締めTest {

    private static final 締めの条件 そろった条件 = new 締めの条件(0, Optional.of(会計期間状態.締め済), false, false);

    @ParameterizedTest
    @CsvSource({ "記帳可, false", "締め申請中, false", "締め済, true", "年次確定, true" })
    void 前の期間が締め終えていれば申請できる(会計期間状態 前, boolean 申請できる) {
        締めの条件 条件 = new 締めの条件(0, Optional.of(前), false, false);

        assertThat(期間(1, 会計期間状態.記帳可).締めを申請できる(条件)).isEqualTo(申請できる);
        assertThat(条件.満たす()).isEqualTo(申請できる);
    }

    @Test
    void 繰越が要る年度の期間は_条件がそろっても申請できない() {
        締めの条件 条件 = new 締めの条件(0, Optional.of(会計期間状態.締め済), true, false);

        assertThat(条件.満たさない理由()).containsExactly(
                "翌年度への繰越がまだないため、この年度の締めは申請できません。繰越ができるようになるまでお待ちください。");
    }

    @Test
    void 最初の期間は_前の期間がなくても申請できる() {
        会計期間 申請中 = 期間(1, 会計期間状態.記帳可).締めを申請する(new 締めの条件(0, Optional.empty(), false, false));

        assertThat(申請中.状態()).isEqualTo(会計期間状態.締め申請中);
        assertThat(申請中.記帳できる()).isFalse();
    }

    @Test
    void 満たさない理由は_すべて挙げる() {
        締めの条件 条件 = new 締めの条件(2, Optional.of(会計期間状態.記帳可), false, false);

        assertThat(条件.満たさない理由()).containsExactly(
                "未確定の仕訳が 2 件あります。確定するか削除してください。", "前の期間が締め済ではありません。先に前の月を締めてください。");
        Supplier<会計期間> 申請 = 申請する(期間(2, 会計期間状態.記帳可), 条件);
        assertThatThrownBy(申請::get)
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("未確定の仕訳が 2 件あります。確定するか削除してください。"
                        + "前の期間が締め済ではありません。先に前の月を締めてください。");
    }

    @ParameterizedTest
    @EnumSource(value = 会計期間状態.class, names = "記帳可", mode = EnumSource.Mode.EXCLUDE)
    void 記帳可でない期間は_条件がそろっても申請できない(会計期間状態 状態) {
        assertThat(期間(1, 状態).締めを申請できる(そろった条件)).isFalse();
        Supplier<会計期間> 申請 = 申請する(期間(1, 状態), そろった条件);
        assertThatThrownBy(申請::get)
                .isInstanceOf(業務ルール違反.class).hasMessage("記帳可の期間だけ、締めを申請できます。");
    }

    @Test
    void 締め申請中の期間は_取り下げると記帳可に戻る() {
        会計期間 戻した = 期間(1, 会計期間状態.締め申請中).締めを取り下げる();

        assertThat(戻した.状態()).isEqualTo(会計期間状態.記帳可);
    }

    @ParameterizedTest
    @EnumSource(value = 会計期間状態.class, names = "締め申請中", mode = EnumSource.Mode.EXCLUDE)
    void 締め申請中でない期間は_取り下げできない(会計期間状態 状態) {
        assertThat(期間(1, 状態).締めを取り下げられる()).isFalse();
        会計期間 対象 = 期間(1, 状態);
        assertThatThrownBy(対象::締めを取り下げる).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 締め申請中の期間は_承認で締め済に_差し戻しで記帳可になる() {
        会計期間 申請中 = 期間(1, 会計期間状態.締め申請中);

        assertThat(申請中.締めを承認する(そろった条件).状態()).isEqualTo(会計期間状態.締め済);
        assertThat(申請中.締めを差し戻す().状態()).isEqualTo(会計期間状態.記帳可);
    }

    @Test
    void 条件を満たさなければ_承認できない() {
        会計期間 申請中 = 期間(1, 会計期間状態.締め申請中);
        締めの条件 条件 = new 締めの条件(1, Optional.empty(), false, false);

        Supplier<会計期間> 承認 = () -> 申請中.締めを承認する(条件);

        assertThatThrownBy(承認::get)
                .isInstanceOf(業務ルール違反.class).hasMessage("未確定の仕訳が 1 件あります。確定するか削除してください。");
    }

    @ParameterizedTest
    @EnumSource(value = 会計期間状態.class, names = "締め申請中", mode = EnumSource.Mode.EXCLUDE)
    void 締め申請中でない期間は_承認も差し戻しもできない(会計期間状態 状態) {
        会計期間 対象 = 期間(1, 状態);
        Supplier<会計期間> 承認 = () -> 対象.締めを承認する(そろった条件);

        assertThatThrownBy(承認::get).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(対象::締めを差し戻す).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 差し戻しの理由は_前後の空白を除いて200字まで() {
        assertThat(new 差し戻しの理由(" " + "あ".repeat(200) + " ").値()).hasSize(200);
        String 長い理由 = "あ".repeat(201);
        assertThatThrownBy(() -> new 差し戻しの理由(長い理由)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> new 差し戻しの理由("  ")).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 前の期間は_開始日が直前の期間() {
        会計期間の一覧 一覧 = new 会計期間の一覧(List.of(
                期間(1, 会計期間状態.締め済), 期間(2, 会計期間状態.締め申請中), 期間(3, 会計期間状態.記帳可)));

        assertThat(一覧.前の期間(期間(3, 会計期間状態.記帳可)).map(会計期間::状態)).contains(会計期間状態.締め申請中);
        assertThat(一覧.前の期間(期間(1, 会計期間状態.締め済))).isEmpty();
        assertThat(一覧.番号の期間(new 会計期間ID(new 決算期(2027), new 月度(2)))).isPresent();
        assertThat(一覧.番号の期間(new 会計期間ID(new 決算期(2028), new 月度(2)))).isEmpty();
    }

    private static Supplier<会計期間> 申請する(会計期間 対象, 締めの条件 条件) {
        return () -> 対象.締めを申請する(条件);
    }

    private static 会計期間 期間(int 月, 会計期間状態 状態) {
        LocalDate 開始 = LocalDate.of(2027, 3 + 月, 1);
        return new 会計期間(new 会計期間ID(new 決算期(2027), new 月度(月)),
                new 期間(開始, 開始.plusMonths(1).minusDays(1)), 状態);
    }
}
