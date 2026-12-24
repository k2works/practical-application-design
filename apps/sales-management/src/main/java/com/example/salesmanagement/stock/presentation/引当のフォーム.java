package com.example.salesmanagement.stock.presentation;

/**
 * 引当画面の入力。画面に戻すときに入力を残すため、すべて文字列のまま持つ。
 */
public record 引当のフォーム(String product, String quantity, String purposeType, String purposeNumber) {

    public static 引当のフォーム 空() {
        return new 引当のフォーム("", "", "", "");
    }
}
