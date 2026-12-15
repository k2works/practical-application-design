package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 端末で入力中の明細の 1 行。金額は持たない。
 */
@ValueObject
public record 下書きの行(商品コード 商品コード, int 個数) {

    private static final int 数量の上限 = 99_999;

    public 下書きの行 {
        if (個数 > 数量の上限) {
            throw new 業務ルール違反("数量は 99999 までです");
        }
    }
}
