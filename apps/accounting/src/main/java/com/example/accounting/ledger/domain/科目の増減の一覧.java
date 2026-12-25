package com.example.accounting.ledger.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 科目の増減の一覧。
 * 1 つの科目は 1 回だけ現れ、コードの順に並ぶ。
 */
@ValueObject
public record 科目の増減の一覧(List<科目の増減> 値) {

    public 科目の増減の一覧 {
        値 = List.copyOf(値);
    }
}
