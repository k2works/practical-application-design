package com.example.productionmanagement.master.domain;

import java.util.List;
import java.util.stream.Stream;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品を作る工程の並び。ロットを作るときに、ロットの工程の元になる。 */
@ValueObject
public record 標準工程(List<工程コード> 値) {

    public 標準工程 {
        値 = List.copyOf(値);
    }

    static 標準工程 並べる(String... コード) {
        return new 標準工程(Stream.of(コード).map(工程コード::new).toList());
    }

    /** 工程がない製品は、ロットを作らない。 */
    public boolean 決まっている() {
        return !値.isEmpty();
    }
}
