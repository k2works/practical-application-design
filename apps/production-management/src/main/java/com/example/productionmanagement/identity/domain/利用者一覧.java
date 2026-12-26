package com.example.productionmanagement.identity.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** ログイン ID の順の利用者。停止した利用者も含む。 */
@ValueObject
public record 利用者一覧(List<利用者> 値) {

    public 利用者一覧 {
        値 = List.copyOf(値);
    }
}
