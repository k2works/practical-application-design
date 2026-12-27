package com.example.accounting.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 取引先の一覧。
 * コードの順に並ぶ。
 */
@ValueObject
public record 取引先の一覧(List<取引先> 値) {

    public 取引先の一覧 {
        値 = List.copyOf(値);
    }
}
