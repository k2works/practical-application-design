package com.example.productionmanagement.demand.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 確定した需要計画の数と、そのとき見ていた予測の数。版は、まだ確定していなければ 0。 */
@ValueObject
public record 確定の内容(Integer 数量, Integer 根拠予測数, int 版) {

    public static final 確定の内容 未確定 = new 確定の内容(null, null, 0);

    public boolean 確定済() {
        return 数量 != null;
    }
}
