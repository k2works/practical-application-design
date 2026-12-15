package com.example.salesmanagement.product.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.金額;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 商品の登録で受け付ける値の規則（US-01、M5、M6）。 */
class 登録の内容の規則Test {

    @ParameterizedTest
    @CsvSource({"非課税,軽減税率", "非課税,標準税率", "外税,非課税", "内税,非課税"})
    void 非課税は税区分と税率区分の両方でそろえる(税区分 税区分, 税率区分 税率区分) {
        Supplier<税の扱い> 作る = () -> new 税の扱い(税区分, 税率区分, 円未満の丸め方.切り捨て);

        assertThatThrownBy(作る::get).isInstanceOf(業務ルール違反.class).hasMessageContaining("非課税");
    }

    @Test
    void 両方が非課税なら作れる() {
        assertThatCode(() -> new 税の扱い(税区分.非課税, 税率区分.非課税, 円未満の丸め方.切り捨て))
                .doesNotThrowAnyException();
    }

    @Test
    void 単価は100万円まで() {
        金額 超過 = new 金額(1_000_001);
        Supplier<単価> 作る = () -> new 単価(超過);

        assertThatThrownBy(作る::get).isInstanceOf(業務ルール違反.class).hasMessageContaining("1,000,000 円以下");
    }

    @ParameterizedTest
    @CsvSource({"-1", "1000001"})
    void 原価は0円以上100万円以下(long 円) {
        金額 原価 = new 金額(円);
        Supplier<規格と原価> 作る = () -> new 規格と原価(null, 原価);

        assertThatThrownBy(作る::get).isInstanceOf(業務ルール違反.class).hasMessageContaining("原価");
    }

    @Test
    void 規格は100文字まで() {
        String 長い規格 = "a".repeat(101);
        Supplier<規格と原価> 作る = () -> new 規格と原価(長い規格, null);

        assertThatThrownBy(作る::get).isInstanceOf(業務ルール違反.class).hasMessageContaining("規格");
    }
}
