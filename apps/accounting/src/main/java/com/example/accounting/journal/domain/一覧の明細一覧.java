package com.example.accounting.journal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 一覧の明細一覧。
 * 仕訳の起票日の順、仕訳の中では行の順。
 */
@ValueObject
public record 一覧の明細一覧(List<一覧の明細> 値) {

    public 一覧の明細一覧 {
        値 = List.copyOf(値);
    }
}
