package com.example.accounting.journal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取込ファイルの 1 行の欄。 */
@ValueObject
public record 取込の欄(List<String> 値) {

    public 取込の欄 {
        値 = List.copyOf(値);
    }
}
