package com.example.salesmanagement.stock.presentation;

/**
 * 棚卸を確定したあと、入力の画面に見せる結果。
 */
public record 確定した棚卸(String 棚卸番号, int 調整したロット, long 廃棄したロット) {
}
