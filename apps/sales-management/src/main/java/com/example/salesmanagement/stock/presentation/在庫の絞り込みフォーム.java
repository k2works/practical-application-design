package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.stock.application.在庫の条件;

/**
 * 在庫照会の条件の入力（クエリ文字列）。画面に戻すとき入力を残すため、文字列のまま持つ。
 */
public record 在庫の絞り込みフォーム(String temperature, String category, String product, String location, String days) {

    public 在庫の条件 条件にする() {
        return new 在庫の条件(temperature, category, product, location, days);
    }
}
