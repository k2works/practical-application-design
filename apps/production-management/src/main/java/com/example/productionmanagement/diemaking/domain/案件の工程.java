package com.example.productionmanagement.diemaking.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 金型を作る工程。この順に進める。 */
@ValueObject
public enum 案件の工程 {
    設計,
    部品加工,
    組立,
    仕上,
    試作;

    /** 画面で選んだ値から決める。 */
    public static 案件の工程 選ぶ(String 値) {
        return Stream.of(values())
                .filter(工程 -> 工程.name().equals(値))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("工程を選んでください"));
    }
}
