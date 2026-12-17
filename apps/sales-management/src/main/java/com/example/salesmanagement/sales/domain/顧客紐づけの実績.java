package com.example.salesmanagement.sales.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間の販売のうち、顧客に紐づいた分（US-21）。件数と金額のそれぞれで持つ。取消は、取消の日に負の値で入る
 * （既存の売上の合計と同じ）ので、期間の分母が 0 以下のときは、率を出さない。
 */
@ValueObject
public record 顧客紐づけの実績(long 販売件数, long 紐づけた販売件数, long 金額, long 紐づけた金額) {

    private static final BigDecimal 百 = BigDecimal.valueOf(100);
    private static final int 率の小数桁 = 1;

    /** 件数の紐づけ率（％）。小数第 1 位で四捨五入する。分母が 0 以下のときは空。 */
    public Optional<BigDecimal> 件数の率() {
        return 率(紐づけた販売件数, 販売件数);
    }

    /** 金額の紐づけ率（％）。小数第 1 位で四捨五入する。分母が 0 以下のときは空。 */
    public Optional<BigDecimal> 金額の率() {
        return 率(紐づけた金額, 金額);
    }

    /** 顧客に紐づかない（匿名の）販売の件数。 */
    public long 未紐づけの件数() {
        return 販売件数 - 紐づけた販売件数;
    }

    /** 顧客に紐づかない（匿名の）販売の金額。 */
    public long 未紐づけの金額() {
        return 金額 - 紐づけた金額;
    }

    private static Optional<BigDecimal> 率(long 部分, long 全体) {
        if (全体 <= 0) {
            return Optional.empty();
        }
        return Optional.of(BigDecimal.valueOf(部分).multiply(百)
                .divide(BigDecimal.valueOf(全体), 率の小数桁, RoundingMode.HALF_UP));
    }
}
