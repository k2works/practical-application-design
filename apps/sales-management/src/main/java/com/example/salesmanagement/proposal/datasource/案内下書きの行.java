package com.example.salesmanagement.proposal.datasource;

/** 案内下書きの 1 行。除外した顧客は、別の表（案内下書き除外）に持つ。 */
public record 案内下書きの行(
        String 番号, String 商品分類コード, String 期間の向き, int 期間の日数, String ギフト実績,
        Integer 来店回数の最小, Integer 来店回数の最大, String 件名, String 本文) {
}
