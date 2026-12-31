package com.example.accounting.journal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 取込ファイルの 1 行。番号は、ファイルの中の行の番号。 */
@ValueObject
public record 取込の行(int 番号, 取込の欄 欄) {

    boolean 内容がある() {
        return 欄.値().stream().anyMatch(値 -> !値.isEmpty());
    }

    String 欄の値(int 位置) {
        return 欄.値().get(位置);
    }
}
