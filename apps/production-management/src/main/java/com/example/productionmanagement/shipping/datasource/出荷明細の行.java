package com.example.productionmanagement.shipping.datasource;

/** 出荷明細データの行。 */
public record 出荷明細の行(int 出荷行番号, String 引当要求ID, String 品目コード, String 作業指示番号, int 指示数量, String 受注番号, int 受注行番号) {
}
