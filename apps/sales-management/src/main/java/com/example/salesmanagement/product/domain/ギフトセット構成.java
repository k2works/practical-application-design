package com.example.salesmanagement.product.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ギフトセットの構成の 1 つの版。版は追加するだけで、書き換えない（US-05）。
 */
@ValueObject
public record ギフトセット構成(int 版, 構成明細の一覧 内訳) {
}
