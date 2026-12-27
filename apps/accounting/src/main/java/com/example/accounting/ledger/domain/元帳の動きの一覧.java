package com.example.accounting.ledger.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 元帳の動きの一覧。
 * 起票日、仕訳番号の順に並ぶ。
 */
@ValueObject
public record 元帳の動きの一覧(List<元帳の動き> 値) {

    public 元帳の動きの一覧 {
        値 = List.copyOf(値);
    }
}
