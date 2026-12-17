package com.example.salesmanagement.architecture.sample.windowimpl.sales.application;

import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.分類の商品の照会;

/** 分類の商品の窓口を、答える側（product の application）以外で実装する違反の見本。 */
public class MisplacedLookup implements 分類の商品の照会 {

    @Override
    public 商品コードの一覧 商品(String 分類コード) {
        return new 商品コードの一覧(java.util.List.of());
    }
}
