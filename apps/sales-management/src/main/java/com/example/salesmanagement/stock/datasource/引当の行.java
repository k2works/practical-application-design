package com.example.salesmanagement.stock.datasource;
/**
 * 引当データの 1 行。状態は、入出庫履歴から導いた値（引当済み・出庫済・取消）。
 */
public record 引当の行(String 引当番号, String 商品コード, String 呼び出し元の種別, String 呼び出し元の番号, String 状態) {
}
