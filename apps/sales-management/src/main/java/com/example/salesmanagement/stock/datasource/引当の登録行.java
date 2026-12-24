package com.example.salesmanagement.stock.datasource;

/**
 * 引当データの登録内容。再送防止の識別子は、無ければ null。
 */
public record 引当の登録行(
        String 引当番号, String 商品コード, String 呼び出し元の種別, String 呼び出し元の番号, String 再送防止の識別子) {
}
