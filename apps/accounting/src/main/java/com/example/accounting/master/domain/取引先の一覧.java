package com.example.accounting.master.domain;

import java.util.List;
import java.util.Optional;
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

    public Optional<取引先> 探す(取引先コード コード) {
        return 値.stream().filter(一つ -> 一つ.コード().equals(コード)).findFirst();
    }
}
