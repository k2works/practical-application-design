package com.example.salesmanagement.productplan.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 写真のある試作の、連番（1 から。企画の中の記録の順）の一覧。
 */
@ValueObject
public record 写真のある試作の一覧(List<Integer> 連番) {

    public 写真のある試作の一覧 {
        連番 = List.copyOf(連番);
    }

    public boolean ある(int 試作の連番) {
        return 連番.contains(試作の連番);
    }
}
