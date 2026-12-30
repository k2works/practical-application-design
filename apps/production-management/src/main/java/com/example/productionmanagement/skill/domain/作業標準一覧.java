package com.example.productionmanagement.skill.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 新しい版から順の作業標準。 */
@ValueObject
public record 作業標準一覧(List<作業標準> 値) {

    public 作業標準一覧 {
        値 = List.copyOf(値);
    }

    public int 最新の版() {
        return 値.stream().mapToInt(作業標準::版).max().orElse(0);
    }
}
