package com.example.productionmanagement.demand.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class 能力の計算Test {

    private static final 製品コード 製品 = new 製品コード("PROD-0001");
    private static final LocalDate 三月 = LocalDate.of(2039, 3, 1);
    private static final LocalDate 四月 = LocalDate.of(2039, 4, 1);

    @Tag("US-42-AC1")
    @Test
    void ロットにした分は古い月の需要から差し引き_前倒しの分は次の月に回す() {
        需要一覧 需要 = new 需要一覧(List.of(
                new 需要(製品, 三月, 100, new 確定の内容(100, 100, 1)),
                new 需要(製品, 四月, 300, new 確定の内容(300, 300, 1))));

        需要一覧 残り = new ロット済一覧(List.of(new ロット済の数(製品, 350))).差し引く(需要);

        assertThat(残り.値()).extracting(com.example.productionmanagement.demand.domain.需要::数量).containsExactly(50);
    }

    @Tag("US-42-AC3")
    @Test
    void 標準工程から外れた工程と_設備のない工程は_足せないと分かる() {
        工程の標準一覧 標準 = new 工程の標準一覧(List.of(
                new 工程の標準(製品, "板金", new 工程コード("PRESS"), new 設備コード("M-1"), 10, null),
                new 工程の標準(製品, "板金", new 工程コード("ASM"), null, 10, null)));

        assertThat(標準.足せない(仕事("PRESS"))).isFalse();
        assertThat(標準.足せない(仕事("ASM"))).isTrue();
        assertThat(標準.足せない(仕事("FINISH"))).isTrue();
    }

    private static 仕事 仕事(String 工程) {
        return new 仕事(製品, new 工程コード(工程), null, 三月, BigDecimal.TEN);
    }
}
