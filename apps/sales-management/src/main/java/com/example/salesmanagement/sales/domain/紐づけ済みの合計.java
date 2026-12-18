package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 表に出る顧客（上位と 11 位以下）の人数・購入金額・購入回数の合計（US-21、IT15 Q42）。
 * 取り消して 0 円以下になった顧客は、表にも入らないので、合計にも入らない。
 */
@ValueObject
public record 紐づけ済みの合計(long 人数, long 金額, long 回数) {

    /** 顧客がいるか。画面は、いるときだけ行を出す。 */
    public boolean あるか() {
        return 人数 > 0;
    }
}
