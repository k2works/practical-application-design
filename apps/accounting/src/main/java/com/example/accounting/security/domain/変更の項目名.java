package com.example.accounting.security.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 変更の前か後にある項目の名前を、名前の順に並べたもの。 */
@ValueObject
public record 変更の項目名(List<String> 値) {

    public 変更の項目名 {
        値 = List.copyOf(値);
    }
}
