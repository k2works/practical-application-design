package com.example.productionmanagement.planning.domain;

import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットの工程のうち、完了を登録した工順。 */
@ValueObject
public record 完了工順(Set<Integer> 値) {

    public 完了工順 {
        値 = Set.copyOf(値);
    }

    public boolean 含む(int 工順) {
        return 値.contains(工順);
    }
}
