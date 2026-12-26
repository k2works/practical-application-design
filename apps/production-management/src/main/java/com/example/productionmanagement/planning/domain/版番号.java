package com.example.productionmanagement.planning.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 対象週ごとに 1 から数える、計画の版の番号。 */
@ValueObject
public record 版番号(対象週 週, int 番号) {

    static 版番号 最初(対象週 週) {
        return new 版番号(週, 1);
    }

    版番号 次() {
        return new 版番号(週, 番号 + 1);
    }
}
