package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間の顧客別の購入実績のうち、上位に入らなかった顧客の人数と合計金額（US-21）。上位と同じ集まり・同じ並びの、残り。
 * 氏名・顧客番号は持たない（IT7 Q11）。
 */
@ValueObject
public record 十一位以下の集計(long 人数, long 合計金額) {

    /** 上位に入らなかった顧客がいるか。画面は、いるときだけ行を出す。 */
    public boolean あるか() {
        return 人数 > 0;
    }
}
