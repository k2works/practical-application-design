package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * EC 注文の明細 1 行。数量の上限は、商品・販売の規則に任せ、ここには書かない（同じ規則を 2 つのコンテキストに書かない）。
 */
@ValueObject
public record EC注文明細(EC商品コード 商品, int 数量, 金額 金額) {

    private static final int 最小の数量 = 1;

    public EC注文明細 {
        if (数量 < 最小の数量) {
            throw new 業務ルール違反("数量は 1 以上にしてください");
        }
        if (金額.円() < 0) {
            throw new 業務ルール違反("金額は 0 円以上にしてください");
        }
    }

    public static EC注文明細 作る(String EC商品コード, int 数量, long 円) {
        return new EC注文明細(new EC商品コード(EC商品コード), 数量, new 金額(円));
    }
}
