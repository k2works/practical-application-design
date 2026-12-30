package com.example.accounting.period.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの期間の締めの操作。古い順。 */
@ValueObject
public record 締めの履歴(List<締めの操作> 値) {

    public 締めの履歴 {
        値 = List.copyOf(値);
    }
}
