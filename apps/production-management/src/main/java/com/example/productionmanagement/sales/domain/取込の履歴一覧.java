package com.example.productionmanagement.sales.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 新しい順の取込の履歴。 */
@ValueObject
public record 取込の履歴一覧(List<取込の履歴> 値) {

    public 取込の履歴一覧 {
        値 = List.copyOf(値);
    }
}
