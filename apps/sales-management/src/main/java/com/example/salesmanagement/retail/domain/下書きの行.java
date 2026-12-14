package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.商品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 端末で入力中の明細の 1 行。金額は持たない。
 */
@ValueObject
public record 下書きの行(商品コード 商品コード, int 個数) {
}
