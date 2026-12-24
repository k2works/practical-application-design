package com.example.salesmanagement.product.domain;

import com.example.salesmanagement.shared.商品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 入荷できる商品。在庫を管理する商品だけ。ほかのコンテキストは、商品の集約の代わりにこれを受け取る。
 */
@ValueObject
public record 入荷できる商品(商品コード 商品コード, String 名称, 温度帯 温度帯) {
}
