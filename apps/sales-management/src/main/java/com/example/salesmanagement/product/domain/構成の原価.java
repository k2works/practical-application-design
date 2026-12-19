package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 構成商品 1 つの原価と数量。原価が未登録の商品は、原価を持たない。
 */
@ValueObject
public record 構成の原価(金額 原価, int 数量) {
}
