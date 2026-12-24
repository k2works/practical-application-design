package com.example.salesmanagement.stock.presentation;

/**
 * 入荷画面の入力。画面に戻すときに入力を残すため、すべて文字列のまま持つ。
 */
public record 入荷のフォーム(
        String supplier, String product, String quantity, String accepted,
        String expiry, String reason, String lotNumber, String location) {

    public static 入荷のフォーム 空() {
        return new 入荷のフォーム("", "", "", "", "", "", "", "");
    }
}
