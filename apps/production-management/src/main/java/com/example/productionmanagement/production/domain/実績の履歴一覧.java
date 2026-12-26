package com.example.productionmanagement.production.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの工程の完了の記録。古い順。 */
@ValueObject
public record 実績の履歴一覧(List<実績の履歴> 値) {

    public 実績の履歴一覧 {
        値 = List.copyOf(値);
    }
}
