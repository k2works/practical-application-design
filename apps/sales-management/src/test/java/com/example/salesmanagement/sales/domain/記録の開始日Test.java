package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 記録の開始日（US-21、Bolt 79-1）。 */
class 記録の開始日Test {

    @ParameterizedTest(name = "期間の開始 {0}、記録の開始日 {1} なら {2}")
    @CsvSource({
        "2030-12-04, 2029-12-01, true",
        "2030-12-04, 2029-12-02, false",
        "2029-12-15, 2028-12-01, true",
        "2029-12-15, 2028-12-02, false",
        "2030-11-01, 2029-12-01, true",
        // 1 年の期間。開始の年の前の年の 12 月と比べる
        "2030-01-01, 2029-12-01, true",
        "2030-01-01, 2029-12-02, false",
    })
    void 前の年の12月がそろうのは_記録の開始日が前の年の12月1日以前のとき(LocalDate 期間の開始, LocalDate 開始日, boolean そろう) {
        集計期間 期間 = 集計期間.任意(期間の開始, 期間の開始.plusDays(60));

        assertThat(new 記録の開始日(開始日).前の年の十二月がそろうか(期間)).isEqualTo(そろう);
    }
}
