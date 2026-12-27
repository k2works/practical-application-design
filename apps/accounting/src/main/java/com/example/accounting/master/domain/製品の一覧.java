package com.example.accounting.master.domain;

import java.util.List;
import java.util.Optional;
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

    public 製品の一覧 使える() {
        return new 製品の一覧(値.stream().filter(製品::有効).toList());
    }

    public Optional<製品> 探す(製品コード コード) {
        return 値.stream().filter(一つ -> 一つ.コード().equals(コード)).findFirst();
    }
}
