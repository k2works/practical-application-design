package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 表に出る顧客のうち、期間に 2 回以上購入した人数と、期間に初めて購入した人数（US-21）。
 * どちらも 0 以上。紐づけ済みの人数以下であることは、それぞれの集計が守る。
 */
@ValueObject
public record 表の顧客の内訳(long 二回以上, long 初めて) {

    public 表の顧客の内訳 {
        if (二回以上 < 0 || 初めて < 0) {
            throw new IllegalArgumentException("顧客の内訳の人数は、0 以上です: " + 二回以上 + " / " + 初めて);
        }
    }
}
