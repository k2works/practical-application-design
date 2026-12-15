package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 端末で入力中の明細の 1 行。金額は持たない。
 */
@ValueObject
public record 下書きの行(商品コード 商品コード, int 個数) {

    private static final int 個数の上限 = 999;

    public 下書きの行 {
        if (個数 > 個数の上限) {
            throw new 業務ルール違反("個数は 999 までです");
        }
    }
}
