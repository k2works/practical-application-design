package com.example.salesmanagement.product.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 登録する商品の内容。
 */
@ValueObject
public record 商品の内容(商品名 名称, 取扱区分 扱い, 税の扱い 税, 規格と原価 規格と原価) {

    /** 規格と原価は任意のため、無い商品を作れる。 */
    public 商品の内容(商品名 名称, 取扱区分 扱い, 税の扱い 税) {
        this(名称, 扱い, 税, com.example.salesmanagement.product.domain.規格と原価.なし());
    }
}
