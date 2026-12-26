package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** ある顧客と取引のある製品。 */
@ValueObject
public record 取引のある製品(List<製品コード> 値) {

    public 取引のある製品 {
        値 = List.copyOf(値);
    }

    public boolean 含む(製品コード コード) {
        return 値.contains(コード);
    }
}
