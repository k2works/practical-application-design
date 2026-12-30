package com.example.productionmanagement.demand.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class 需要Test {

    private static final LocalDate 三月 = LocalDate.of(2039, 3, 1);

    @Tag("US-40-AC3")
    @Test
    void 月の数を月曜に均等に割り振り_余りは早い週に足す() {
        需要 対象 = new 需要(new 製品コード("PROD-0001"), 三月, 10, 確定の内容.未確定);

        assertThat(対象.週別().値()).extracting(週の需要::週).containsExactly(LocalDate.of(2039, 3, 7),
                LocalDate.of(2039, 3, 14), LocalDate.of(2039, 3, 21), LocalDate.of(2039, 3, 28));
        assertThat(対象.週別().値()).extracting(週の需要::数量).containsExactly(3, 3, 2, 2);
    }

    @Tag("US-40-AC4")
    @Test
    void 確定の後で予測の数が変わると_改訂と分かる() {
        assertThat(new 需要(new 製品コード("PROD-0001"), 三月, 12, new 確定の内容(10, 10, 1)).予測が改訂された()).isTrue();
        assertThat(new 需要(new 製品コード("PROD-0001"), 三月, 10, new 確定の内容(8, 10, 1)).予測が改訂された()).isFalse();
    }
}
