package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** その工程で使う設備の候補。 */
@ValueObject
public record 設備候補(List<設備コード> 値) {

    public 設備候補 {
        値 = List.copyOf(値);
    }
}
