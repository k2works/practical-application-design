package com.example.productionmanagement.sales.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの受注の明細。行番号の順に並び、1 つ以上ある。 */
@ValueObject
public record 受注明細一覧(List<受注明細> 値) {

    public 受注明細一覧 {
        値 = List.copyOf(値);
    }

    public 受注明細 一行目() {
        return 値.getFirst();
    }
}
