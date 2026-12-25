package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 行番号。
 */
@ValueObject
public record 行番号(int 値) {

    private static final int 最小 = 1;

    public 行番号 {
        if (値 < 最小) {
            throw new 業務ルール違反("行番号は 1 以上にしてください。");
        }
    }
}
