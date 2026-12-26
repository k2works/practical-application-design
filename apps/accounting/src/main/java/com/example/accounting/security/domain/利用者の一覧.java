package com.example.accounting.security.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用者の一覧。
 */
@ValueObject
public record 利用者の一覧(List<登録利用者> 値) {

    public 利用者の一覧 {
        値 = List.copyOf(値);
    }
}
