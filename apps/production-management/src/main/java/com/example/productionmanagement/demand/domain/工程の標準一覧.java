package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品と工順の順の標準工程。 */
@ValueObject
public record 工程の標準一覧(List<工程の標準> 値) {

    public 工程の標準一覧 {
        値 = List.copyOf(値);
    }

    public Optional<工程の標準> 探す(仕事 仕事) {
        return 値.stream()
                .filter(一つ -> 一つ.製品().equals(仕事.製品()) && 仕事.工程().equals(一つ.工程()))
                .findFirst();
    }

    public 工程の標準一覧 製品の工程(製品コード 製品) {
        return new 工程の標準一覧(値.stream().filter(一つ -> 一つ.製品().equals(製品) && 一つ.工程() != null).toList());
    }

    /** 標準工程から外れた工程、1 日の加工数か設備が決まっていない工程は、負荷に足せない。 */
    public boolean 足せない(仕事 仕事) {
        return 探す(仕事)
                .filter(工程 -> 工程.加工数() != null && (仕事.割当設備() != null || 工程.設備() != null))
                .isEmpty();
    }

    public String 製品名(製品コード 製品) {
        return 値.stream().filter(一つ -> 一つ.製品().equals(製品)).map(工程の標準::製品名)
                .findFirst().orElse(製品.値());
    }
}
