package com.example.salesmanagement.product.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 登録する商品の内容。
 */
@ValueObject
public record 商品の内容(商品名 名称, 取扱区分 扱い, 税の扱い 税) {
}
