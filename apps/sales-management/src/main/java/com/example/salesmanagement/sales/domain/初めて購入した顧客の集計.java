package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間に初めて購入した顧客の人数（US-21、IT16 Q47）。期間の中に購入があり、期間より前に購入がない顧客。
 * 会員になった日ではなく、売上の履歴で決める（売上のコンテキストは、顧客の表を読まない）。
 */
@ValueObject
public record 初めて購入した顧客の集計(long 人数, long 紐づけ済みの人数) {

    public 初めて購入した顧客の集計 {
        if (人数 < 0 || 紐づけ済みの人数 < 人数) {
            throw new IllegalArgumentException(
                    "初めて購入した顧客の人数は、0 以上で、紐づけ済みの人数以下です: " + 人数 + " / " + 紐づけ済みの人数);
        }
    }

    /** 紐づけ済みの顧客がいるか。画面は、いるときだけ行を出す。 */
    public boolean あるか() {
        return 紐づけ済みの人数 > 0;
    }
}
