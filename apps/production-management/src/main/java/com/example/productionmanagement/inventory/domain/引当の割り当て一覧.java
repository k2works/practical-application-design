package com.example.productionmanagement.inventory.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 割り当てる順に並ぶ。1 つの受注明細に、いくつかのロットから割り当てることもある。 */
@ValueObject
public record 引当の割り当て一覧(List<引当の割り当て> 値) {

    public 引当の割り当て一覧 {
        値 = List.copyOf(値);
    }

    public 引当の割り当て一覧 先の割り当て(引当先 先) {
        return new 引当の割り当て一覧(値.stream().filter(一つ -> 一つ.先().equals(先)).toList());
    }

    public int 合計() {
        return 値.stream().mapToInt(引当の割り当て::数).sum();
    }
}
