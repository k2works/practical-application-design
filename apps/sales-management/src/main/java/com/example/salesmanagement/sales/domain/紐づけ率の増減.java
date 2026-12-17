package com.example.salesmanagement.sales.domain;

import java.math.BigDecimal;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 今期の顧客紐づけ率と、前の期間の率の比べ方（US-21）。増減は、画面に出す丸めた率（小数第 1 位）の差（ポイント）。
 * どちらかの期間で率が出せない（販売が 0 件・取消だけ）ときは、比べない。
 * 売上の金額の比べ方 {@link 前期比} は割合で、こちらは率の差。
 */
@ValueObject
public record 紐づけ率の増減(顧客紐づけの実績 今期, 顧客紐づけの実績 前期) {

    /** 件数の紐づけ率の増減（ポイント）。比べられないときは空。 */
    public Optional<BigDecimal> 件数の増減() {
        return 差(今期.件数の率(), 前期.件数の率());
    }

    /** 金額の紐づけ率の増減（ポイント）。比べられないときは空。 */
    public Optional<BigDecimal> 金額の増減() {
        return 差(今期.金額の率(), 前期.金額の率());
    }

    /** 件数の率を比べられない理由。比べられるときは空。 */
    public Optional<比べられない理由> 件数の比べられない理由() {
        return 理由(今期.件数の率(), 前期.件数の率());
    }

    /** 金額の率を比べられない理由。比べられるときは空。 */
    public Optional<比べられない理由> 金額の比べられない理由() {
        return 理由(今期.金額の率(), 前期.金額の率());
    }

    /** 件数か金額のどちらかで、前の期間と比べられるか。 */
    public boolean 比べられるか() {
        return 件数の増減().isPresent() || 金額の増減().isPresent();
    }

    private static Optional<比べられない理由> 理由(Optional<BigDecimal> 今期の率, Optional<BigDecimal> 前期の率) {
        if (今期の率.isEmpty()) {
            return Optional.of(比べられない理由.今期の率が出せない);
        }
        return 前期の率.isEmpty() ? Optional.of(比べられない理由.前の期間の率が出せない) : Optional.empty();
    }

    private static Optional<BigDecimal> 差(Optional<BigDecimal> 今期の率, Optional<BigDecimal> 前期の率) {
        return 今期の率.flatMap(今 -> 前期の率.map(今::subtract));
    }
}
