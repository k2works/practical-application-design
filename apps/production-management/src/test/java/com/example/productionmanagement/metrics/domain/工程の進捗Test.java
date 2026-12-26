package com.example.productionmanagement.metrics.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 遅れ判定のデシジョンテーブル（ドメインモデル 8.3）と、指標の数え方。 */
class 工程の進捗Test {

    private static final LocalDate 予定日 = LocalDate.of(2027, 2, 8);

    @ParameterizedTest
    @CsvSource(nullValues = "-", value = {
        "0, -, false, 未着手, false",
        "0, -, true, 仕掛, false",
        "1, -, false, 未着手, true",
        "1, -, true, 仕掛, true",
        "0, 100, true, 完了, false",
        "1, 101, true, 完了, false",
        "0, 99, true, 一部完了, true",
        "1, 0, false, 一部完了, true"
    })
    void 予定日と実績で_状態と遅れが決まる(int 経過日数, Integer 加工数, boolean 着手済, 進捗の状態 状態, boolean 遅れ) {
        工程の進捗 工程 = 工程(予定日, 加工数, 着手済);

        assertThat(工程.状態()).isEqualTo(状態);
        assertThat(工程.遅れている(予定日.plusDays(経過日数))).isEqualTo(遅れ);
    }

    @Test
    void 対象週より前の工程は_遅れたままのものだけ残す() {
        工程の進捗一覧 一覧 = new 工程の進捗一覧(List.of(
                工程(予定日.minusDays(7), 100, true), 工程(予定日.minusDays(6), null, false), 工程(予定日, null, false)));

        工程の進捗一覧 見る分 = 一覧.見る分(対象週.含む(予定日.plusDays(3)), 予定日);

        assertThat(見る分.値()).extracting(工程の進捗::予定日).containsExactly(予定日.minusDays(6), 予定日);
        assertThat(見る分.遅れの件数(予定日)).isOne();
    }

    @Test
    void 納期遵守率は_納期までに納品した割合で_小数1桁に切り捨てる() {
        納品した明細一覧 明細 = new 納品した明細一覧(List.of(納品(予定日), 納品(予定日.minusDays(1)), 納品(予定日.plusDays(1))));

        assertThat(明細.遵守率()).contains("66.6");
        assertThat(明細.遅れた明細().値()).hasSize(1);
        assertThat(new 納品した明細一覧(List.of()).遵守率()).isEmpty();
    }

    @Test
    void 期間は_月か_月曜からの週() {
        assertThat(指標の期間.月(予定日)).isEqualTo(new 指標の期間(LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 28)));
        assertThat(指標の期間.週(予定日.plusDays(6))).isEqualTo(new 指標の期間(予定日, 予定日.plusDays(6)));
    }

    private static 工程の進捗 工程(LocalDate 予定, Integer 加工数, boolean 着手済) {
        return new 工程の進捗("LT", "P", "製品", 1, "プレス加工", "", 予定, 100, 加工数, 着手済);
    }

    private static 納品した明細 納品(LocalDate 納品日) {
        return new 納品した明細("SO", 1, "顧客", "製品", 予定日, 納品日, "");
    }
}
