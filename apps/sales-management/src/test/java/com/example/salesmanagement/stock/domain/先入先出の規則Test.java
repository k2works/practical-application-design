package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class 先入先出の規則Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Test
    void US32_1a_期限の早い順に並び_同じ期限はロット番号順() {
        引当候補の一覧 全部 = new 引当候補の一覧(List.of(
                候補("L-3", 10, 5), 候補("L-2", 5, 5), 候補("L-1", 5, 5)));

        assertThat(先入先出の規則.候補を選ぶ(全部, 今日).候補())
                .extracting(候補 -> 候補.ロット().値())
                .containsExactly("L-1", "L-2", "L-3");
    }

    @Test
    void US32_1b_期限が今日より前のロットは候補に出ない_今日の期限は出る() {
        引当候補の一覧 全部 = new 引当候補の一覧(List.of(候補("切れ", -1, 5), 候補("今日", 0, 5)));

        assertThat(先入先出の規則.候補を選ぶ(全部, 今日).候補())
                .extracting(候補 -> 候補.ロット().値())
                .containsExactly("今日");
    }

    @Test
    void US32_残数が0のロットは候補に出ない() {
        引当候補の一覧 全部 = new 引当候補の一覧(List.of(候補("空", 3, 0), 候補("有", 3, 1)));

        assertThat(先入先出の規則.候補を選ぶ(全部, 今日).候補())
                .extracting(候補 -> 候補.ロット().値())
                .containsExactly("有");
    }

    private static 引当候補 候補(String ロット, int 期限までの日数, int 残数) {
        return new 引当候補(new ロット番号(ロット), new 期限(今日.plusDays(期限までの日数)), new 残数(残数));
    }
}
