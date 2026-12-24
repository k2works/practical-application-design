package com.example.salesmanagement.stock.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 選べる保管場所の並び。コードの順。 */
@ValueObject
public record ロケーションの一覧(List<ロケーション> ロケーション) {

    public ロケーションの一覧 {
        ロケーション = List.copyOf(ロケーション);
    }
}
