package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 期間の、顧客に紐づいた販売の割合（紐づけ率）と、顧客別の購入実績の上位（US-21）。同じ時点で読んだ値。 */
@ValueObject
public record 顧客の購入状況(顧客紐づけの実績 紐づけ, 顧客別の購入実績の一覧 上位) {
}
