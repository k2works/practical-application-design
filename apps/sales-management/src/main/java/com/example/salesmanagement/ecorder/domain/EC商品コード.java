package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC 側の商品コード。本システムの商品コードとは、EC 商品対応で結ぶ。 */
@ValueObject
public record EC商品コード(String 値) {

    private static final int 上限 = 64;

    public EC商品コード {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("EC 商品コードがありません");
        }
        値 = 値.strip();
        if (値.length() > 上限) {
            throw new 業務ルール違反("EC 商品コードは、" + 上限 + " 文字までです");
        }
    }
}
