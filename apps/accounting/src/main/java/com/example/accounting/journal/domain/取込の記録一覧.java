package com.example.accounting.journal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込みの記録の並び。新しい順。 */
@ValueObject
public record 取込の記録一覧(List<取込の記録> 値) {

    public 取込の記録一覧 {
        値 = List.copyOf(値);
    }
}
