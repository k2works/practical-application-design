package com.example.salesmanagement.sales.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間の顧客別の購入実績のうち、上位に入らなかった顧客の人数・合計金額・購入回数の合計（US-21）。上位と同じ集まり・同じ並びの、残り。
 * 氏名・顧客番号は持たない（IT7 Q11）。顧客は、購入金額が 0 円より大きい人だけなので、人数が 0 のときだけ、合計金額と購入回数が 0 になる。
 * 購入回数は、期間の内の符号つきの件数なので、期間の前の販売を期間の内で取り消すと、負になりうる（IT15 レビュー）。負の値は、そのまま数える。
 */
@ValueObject
public record 十一位以下の集計(long 人数, long 合計金額, long 購入回数) {

    public 十一位以下の集計 {
        if (人数 < 0 || 合計金額 < 0 || (人数 == 0) != (合計金額 == 0) || (人数 == 0 && 購入回数 != 0)) {
            throw new IllegalArgumentException(
                    "人数・合計金額・購入回数が食い違っています：" + 人数 + "、" + 合計金額 + "、" + 購入回数);
        }
    }

    /** 上位に入らなかった顧客がいるか。画面は、いるときだけ行を出す。 */
    public boolean あるか() {
        return 人数 > 0;
    }

    /** 1 人あたりの平均金額（円）。小数点以下は四捨五入する（半分は切り上げ）。顧客がいなければ 0。 */
    public long 平均金額() {
        return あるか()
                ? BigDecimal.valueOf(合計金額).divide(BigDecimal.valueOf(人数), 0, RoundingMode.HALF_UP).longValueExact()
                : 0;
    }
}
