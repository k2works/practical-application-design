package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間の顧客別の購入実績のうち、上位に入らなかった顧客の人数と合計金額（US-21）。上位と同じ集まり・同じ並びの、残り。
 * 氏名・顧客番号は持たない（IT7 Q11）。
 */
@ValueObject
public record 十一位以下の集計(long 人数, long 合計金額) {

    public 十一位以下の集計 {
        // 顧客は、購入金額が 0 円より大きい人だけ。人数が 0 のときだけ、合計金額が 0 になる
        if (人数 < 0 || (人数 == 0) != (合計金額 == 0) || 合計金額 < 0) {
            throw new IllegalArgumentException("人数と合計金額が食い違っています：人数 " + 人数 + "、合計金額 " + 合計金額);
        }
    }

    /** 上位に入らなかった顧客がいるか。画面は、いるときだけ行を出す。 */
    public boolean あるか() {
        return 人数 > 0;
    }
}
