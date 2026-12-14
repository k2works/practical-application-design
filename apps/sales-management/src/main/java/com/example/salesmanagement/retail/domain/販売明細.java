package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販売の明細。個数売りは、単価 × 個数。
 */
@ValueObject
public record 販売明細(販売する品 品, 値付け 値付け, int 個数) {

    public 販売明細 {
        if (個数 <= 0) {
            throw new 業務ルール違反("個数は 1 以上で入力してください");
        }
    }

    public 金額 金額() {
        return 値付け.単価().金額().掛ける(個数);
    }

    public 金額 消費税額() {
        return 値付け.税区分().消費税(金額(), 値付け.税率(), 値付け.丸め方());
    }

    public 金額 税込金額() {
        return 値付け.税区分().税込(金額(), 消費税額());
    }
}
