package com.example.productionmanagement.master.domain;

import java.util.Map;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品ごとの、工程で使う金型の名称。金型を決めていない工程は、持たない。 */
@ValueObject
public record 使用金型一覧(Map<製品コード, Map<工程コード, String>> 値) {

    public 使用金型一覧 {
        値 = Map.copyOf(値);
    }

    /** 決めていなければ空。 */
    public String 名称(製品コード 製品, 工程コード 工程) {
        return 値.getOrDefault(製品, Map.of()).getOrDefault(工程, "");
    }
}
