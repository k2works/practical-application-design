package com.example.productionmanagement.inventory.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 棚卸の並び。新しい順。 */
@ValueObject
public record 棚卸一覧(List<棚卸> 値) {

    public 棚卸一覧 {
        値 = List.copyOf(値);
    }
}
