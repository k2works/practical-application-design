package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品コードの集まり。 */
@ValueObject
public record 製品の集まり(Set<製品コード> 値) {

    public 製品の集まり {
        値 = Set.copyOf(値);
    }

    public boolean 含む(製品コード 製品) {
        return 値.contains(製品);
    }
}
