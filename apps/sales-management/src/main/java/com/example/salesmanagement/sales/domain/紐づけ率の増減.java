package com.example.salesmanagement.sales.domain;

import java.math.BigDecimal;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 今期の顧客紐づけ率と、前の期間の率の比べ方（US-21）。差は、画面に出す丸めた率（小数第 1 位）の差（ポイント）。
 * どちらかの期間で率が出せない（販売が 0 件・取消が販売を上回る）ときは、比べない。どちらも出せないときは、今期を先に伝える。
 * 売上の金額の比べ方 {@link 前期比} は割合で、こちらは率の差。
 */
@ValueObject
public record 紐づけ率の増減(顧客紐づけの実績 今期, 顧客紐づけの実績 前期) {

    /** 件数の紐づけ率を、前の期間と比べた結果。 */
    public 比べた結果 件数の比べた結果() {
        return 比べる(今期.件数の率(), 前期.件数の率());
    }

    /** 金額の紐づけ率を、前の期間と比べた結果。 */
    public 比べた結果 金額の比べた結果() {
        return 比べる(今期.金額の率(), 前期.金額の率());
    }

    /** 件数か金額のどちらかで、前の期間と比べられるか。 */
    public boolean 比べられるか() {
        return 件数の比べた結果() instanceof 比べた結果.比べられた || 金額の比べた結果() instanceof 比べた結果.比べられた;
    }

    private static 比べた結果 比べる(Optional<BigDecimal> 今期の率, Optional<BigDecimal> 前期の率) {
        return 今期の率
                .map(今 -> 前期の率
                        .<比べた結果>map(前 -> new 比べた結果.比べられた(今.subtract(前)))
                        .orElseGet(() -> new 比べた結果.比べられない(比べられない理由.前の期間の率が出せない)))
                .orElseGet(() -> new 比べた結果.比べられない(比べられない理由.今期の率が出せない));
    }
}
