package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.商品コード;
import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間の、商品ごとの売上。数量は、単位（g または個）の数。金額は税込で、取消は打ち消した後の値。
 * 件数を絞ったときの「その他」は、商品コードと数量を持たない。
 */
@ValueObject
public record 商品の売上(商品コード 商品コード, String 商品名, String 区分, String 単位, BigDecimal 数量, long 金額) {

    private static final String その他の名前 = "その他";

    public static 商品の売上 まとめた分(long 金額) {
        return new 商品の売上(null, その他の名前, "", "", null, 金額);
    }

    public boolean その他() {
        return 商品コード == null;
    }
}
