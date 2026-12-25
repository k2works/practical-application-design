package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 登録した順の製品。 */
@ValueObject
public record 製品一覧(List<製品> 値) {

    public 製品一覧 {
        値 = List.copyOf(値);
    }
}
