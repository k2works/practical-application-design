package com.example.salesmanagement.retail.datasource;

/**
 * 記録した販売の、見出しと明細 1 行を合わせた 1 行。
 */
public record 記録した販売の行(
        String 番号,
        long 販売金額,
        long 消費税額,
        long 販売合計,
        String 商品コード,
        int 数量,
        String 顧客コード,
        String 支払手段) {
}
