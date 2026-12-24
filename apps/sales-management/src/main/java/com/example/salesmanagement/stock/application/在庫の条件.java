package com.example.salesmanagement.stock.application;

/**
 * 在庫照会の画面の条件（入力した文字のまま）。空（null も）の条件は、絞らない。
 */
public record 在庫の条件(String 温度帯, String 区分, String 商品, String 場所, String 残日数) {
}
