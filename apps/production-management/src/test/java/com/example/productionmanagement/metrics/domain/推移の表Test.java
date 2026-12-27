package com.example.productionmanagement.metrics.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** 在庫と段取時間の推移の表（US-35）。 */
class 推移の表Test {

    private final 推移の月 月 = 推移の月.直近(LocalDate.of(2027, 2, 15));

    @Test
    void 指定した月までの六か月を並べる() {
        assertThat(月.値()).hasSize(6);
        assertThat(月.最初の日()).isEqualTo("2026-09-01");
        assertThat(月.次の月()).isEqualTo("2027-03-01");
    }

    @Tag("US-06-AC5")
    @Tag("US-10-AC3")
    @Test
    void まとめた値の大きい順に並べ_記録のない月は空にする() {
        推移の表 表 = 推移の表.まとめる(月, new 推移の点一覧(List.of(
                点("少ない", "2027-02-01", 5), 点("多い", "2027-02-01", 30), 点("多い", "2027-01-01", 1),
                点("平均あり", "2027-01-01", 100), 点("平均あり", null, 10))));

        assertThat(表.値()).extracting(推移の行::名前).containsExactly("多い", "平均あり", "少ない");
        assertThat(表.値().getFirst().月の値().値()).extracting(推移の値::値)
                .containsExactly(null, null, null, null, BigDecimal.ONE, BigDecimal.valueOf(30));
    }

    private static 推移の点 点(String 名前, String 月, int 値) {
        return new 推移の点(名前, 月 == null ? null : LocalDate.parse(月), BigDecimal.valueOf(値));
    }
}
