package com.example.salesmanagement.productplan.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.金額;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 商品にする前の粗利の見込み（US-28）。試作の原価と、店頭の単価（どちらも税抜）の差。 */
class 粗利の見込みTest {

    @Test
    void 粗利は単価から原価を引いた額で_粗利率は単価に対する割合() {
        粗利の見込み 見込み = 粗利の見込み.見込む(Optional.of(new 金額(320)), new 金額(1000)).orElseThrow();

        assertThat(見込み.原価().円()).isEqualTo(320);
        assertThat(見込み.粗利().円()).isEqualTo(680);
        assertThat(見込み.粗利率()).isEqualByComparingTo(new BigDecimal("68.0"));
    }

    @Test
    void 粗利率は小数第1位までで_四捨五入する() {
        assertThat(粗利の見込み.見込む(Optional.of(new 金額(3)), new 金額(7)).orElseThrow().粗利率())
                .isEqualByComparingTo(new BigDecimal("57.1"));
    }

    @Test
    void 原価が単価を上回ると_粗利は負になる() {
        粗利の見込み 見込み = 粗利の見込み.見込む(Optional.of(new 金額(320)), new 金額(300)).orElseThrow();

        assertThat(見込み.粗利().円()).isEqualTo(-20);
        assertThat(見込み.粗利率()).isEqualByComparingTo(new BigDecimal("-6.7"));
        assertThat(見込み.赤字()).isTrue();
    }

    @Test
    void 原価が無いか_単価が1円に満たないときは_見込めない() {
        assertThat(粗利の見込み.見込む(Optional.empty(), new 金額(1000))).isEmpty();
        assertThat(粗利の見込み.見込む(Optional.of(new 金額(320)), new 金額(0))).isEmpty();
    }
}
