package com.example.salesmanagement.stock.presentation;

import com.example.salesmanagement.stock.domain.再送防止の識別子;

/**
 * 引当画面の入力。画面に戻すときに入力を残すため、すべて文字列のまま持つ。
 * requestId は、画面を開くたびに作る再送防止の識別子（ADR-020）。
 */
public record 引当のフォーム(String product, String quantity, String purposeType, String purposeNumber, String requestId) {

    public static 引当のフォーム 空() {
        return new 引当のフォーム("", "", "", "", 再送防止の識別子.新しく作る().値());
    }
}
