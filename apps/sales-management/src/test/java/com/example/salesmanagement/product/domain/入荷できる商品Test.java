package com.example.salesmanagement.product.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class 入荷できる商品Test {

    @Test
    void 在庫を管理する商品は_温度帯つきで入荷できる() {
        商品 肉 = 商品(商品区分.食肉, 販売単位.計量売り, 温度帯.冷凍);

        入荷できる商品 入荷 = 肉.入荷できる商品().orElseThrow();

        assertThat(入荷.商品コード()).isEqualTo(new 商品コード("P-1"));
        assertThat(入荷.温度帯()).isEqualTo(温度帯.冷凍);
    }

    @Test
    void 在庫を管理しない総菜は入荷できない() {
        assertThat(商品(商品区分.総菜, 販売単位.個数売り, 温度帯.常温).入荷できる商品()).isEmpty();
    }

    private static 商品 商品(商品区分 区分, 販売単位 単位, 温度帯 温度) {
        return new 商品(
                new 商品コード("P-1"),
                new 商品の内容(
                        new 商品名("テスト", "てすと"),
                        new 取扱区分(区分, 単位, 温度),
                        new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て)),
                new 販売条件の履歴(new 販路別販売条件(販路.直営小売, new 単価(new 金額(800)), LocalDate.of(2030, 1, 1))));
    }
}
