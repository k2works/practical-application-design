package com.example.accounting.journal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 取り込めない理由の並び。 */
@ValueObject
public record 取込の誤り一覧(List<取込の誤り> 値) {

    public 取込の誤り一覧 {
        値 = List.copyOf(値);
    }

    public static 取込の誤り一覧 一件(int 行, String 理由) {
        return new 取込の誤り一覧(List.of(new 取込の誤り(行, 理由)));
    }

    public boolean ない() {
        return 値.isEmpty();
    }
}
