package com.example.accounting.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 製品の一覧。
 * コードの順に並ぶ。
 */
@ValueObject
public record 製品の一覧(List<製品> 値) {

    public 製品の一覧 {
        値 = List.copyOf(値);
    }
}
