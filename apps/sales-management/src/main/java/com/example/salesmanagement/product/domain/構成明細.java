package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ギフトセットに詰める商品と数量（US-05）。
 */
@ValueObject
public record 構成明細(商品コード 構成商品コード, int 数量) {

    private static final int 数量の上限 = 999;
    public static final String 数量の理由 = "数量は 1 以上 999 以下の整数で入力してください";

    public 構成明細 {
        if (数量 < 1 || 数量 > 数量の上限) {
            throw new 業務ルール違反(数量の理由);
        }
    }
}
