package com.example.accounting.ledger.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 内訳の増減の一覧。
 * 1 つの組は 1 回だけ現れ、科目・取引先・製品の順に並ぶ。
 */
@ValueObject
public record 内訳の増減の一覧(List<内訳の増減> 値) {

    public 内訳の増減の一覧 {
        値 = List.copyOf(値);
    }
}
