package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.商品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 構成に入れると確かめた商品の、コードと温度帯と数量。商品の集約は持たない。
 */
@ValueObject
public record 構成の選択(商品コード 商品コード, 温度帯 温度帯, int 数量) {
}
