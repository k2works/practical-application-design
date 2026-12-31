package com.example.accounting.statement.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.shared.金額;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** 比較の対象との増減（US-21）。 */
class 比較Test {

    @Test
    void 増減額と増減率を求める() {
        比較 減った = new 比較(金額.円(7_846), 金額.円(10_000));

        assertThat(減った.増減額()).isEqualTo(金額.円(-2_154));
        assertThat(減った.増減率()).contains(new BigDecimal("-21.54"));
    }

    /** 赤字が小さくなったら、率は正にする。 */
    @Test
    void 対象がマイナスのときは_絶対値に対する率にする() {
        assertThat(new 比較(金額.円(-50), 金額.円(-200)).増減率()).contains(new BigDecimal("75.00"));
    }

    @Test
    void 対象がゼロのときは_率を出さない() {
        assertThat(new 比較(金額.円(100), 金額.円(0)).増減率()).isEmpty();
    }
}
