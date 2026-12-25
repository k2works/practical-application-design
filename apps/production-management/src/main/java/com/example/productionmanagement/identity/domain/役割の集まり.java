package com.example.productionmanagement.identity.domain;

import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 人の利用者が持つ役割。 */
@ValueObject
public record 役割の集まり(Set<役割> 値) {

    public 役割の集まり {
        値 = Set.copyOf(値);
    }
}
