package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 登録する製品の内容の並び。 */
@ValueObject
public record 製品の内容一覧(List<製品の内容> 値) {

    public 製品の内容一覧 {
        値 = List.copyOf(値);
    }
}
