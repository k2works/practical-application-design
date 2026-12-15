package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売の明細。個数売りは、単価 × 個数。計量売りは、100 g あたりの単価 × 重量（g）÷ 100 を、商品の丸め方で円にする。
 * 個数は、個数売りでは個数、計量売りでは重量（g）を表す。
 */
@ValueObject
public record 販売明細(販売する品 品, 値付け 値付け, int 個数) {

    private static final int 個数の上限 = 999;
    private static final int 重量の上限 = 99_999;

    public 販売明細 {
        if (個数 <= 0) {
            throw new 業務ルール違反("個数は 1 以上で入力してください");
        }
        if (品.販売単位() == 販売単位.計量売り && 個数 > 重量の上限) {
            throw new 業務ルール違反("重量は " + 重量の上限 + " g までです");
        }
        if (品.販売単位() != 販売単位.計量売り && 個数 > 個数の上限) {
            throw new 業務ルール違反("個数は " + 個数の上限 + " までです");
        }
    }

    public 金額 金額() {
        if (品.販売単位() == 販売単位.計量売り) {
            return 値付け.単価().金額().割合分(BigDecimal.valueOf(個数, 2), 値付け.丸め方());
        }
        return 値付け.単価().金額().掛ける(個数);
    }

    public 金額 消費税額() {
        return 値付け.税区分().消費税(金額(), 値付け.税率(), 値付け.丸め方());
    }

    public 金額 税込金額() {
        return 値付け.税区分().税込(金額(), 消費税額());
    }
}
