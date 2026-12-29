package com.example.productionmanagement.material.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class 所要一覧Test {

    private static final 資材コード 板 = new 資材コード("MAT-0001");
    private static final LocalDate 今週 = LocalDate.of(2027, 1, 4);

    @Tag("US-44-AC2")
    @Test
    void 不足は_在庫とその週までに入る発注を引いた積み上げで数える() {
        所要一覧 所要 = new 所要一覧(List.of(所要(2, "30"), 所要(0, "40"), 所要(1, "50")));
        発注残一覧 残 = new 発注残一覧(List.of(
                new 発注残(板, 今週.plusDays(9), 数("20")), new 発注残(板, 今週.plusWeeks(3), 数("100"))));

        assertThat(所要.過不足(板, 数("60"), 残).値()).containsExactly(
                new 週の過不足(今週, 数("40"), 数("0"), 数("0")),
                new 週の過不足(今週.plusWeeks(1), 数("50"), 数("20"), 数("10")),
                new 週の過不足(今週.plusWeeks(2), 数("30"), 数("0"), 数("40")));
    }

    private static 週の所要 所要(int 週後, String 量) {
        return new 週の所要(板, 今週.plusWeeks(週後), 数(量));
    }

    private static BigDecimal 数(String 値) {
        return new BigDecimal(値);
    }
}
