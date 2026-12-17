package com.example.salesmanagement.sales.datasource;

/** 期間の販売件数・金額と、そのうち顧客に紐づいた分（取消は負で入る）。 */
public record 顧客紐づけの行(long 販売件数, long 紐づけた販売件数, long 金額, long 紐づけた金額) {
}
