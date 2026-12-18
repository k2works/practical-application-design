package com.example.salesmanagement.sales.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間に 2 回以上購入した顧客の人数と、紐づけ済みの顧客の人数（US-21、IT16 Q46）。
 * 購入回数は、期間の内の符号つきの件数（赤伝は引く）で数える。人数は、紐づけ済みの人数を超えない。
 */
@ValueObject
public record 繰り返し購入の集計(long 人数, long 紐づけ済みの人数) {

    private static final BigDecimal 百 = BigDecimal.valueOf(100);
    private static final int 割合の小数桁 = 1;

    public 繰り返し購入の集計 {
        if (人数 < 0 || 紐づけ済みの人数 < 人数) {
            throw new IllegalArgumentException(
                    "2 回以上購入した人数は、0 以上で、紐づけ済みの人数以下です: " + 人数 + " / " + 紐づけ済みの人数);
        }
    }

    /** 紐づけ済みの顧客がいるか。画面は、いるときだけ行を出す。 */
    public boolean あるか() {
        return 紐づけ済みの人数 > 0;
    }

    /** 紐づけ済みの顧客のうち、2 回以上購入した割合（％）。小数第 1 位で四捨五入する。紐づけ済みが 0 人なら空。 */
    public Optional<BigDecimal> 割合() {
        if (紐づけ済みの人数 == 0) {
            return Optional.empty();
        }
        return Optional.of(BigDecimal.valueOf(人数).multiply(百)
                .divide(BigDecimal.valueOf(紐づけ済みの人数), 割合の小数桁, RoundingMode.HALF_UP));
    }
}
