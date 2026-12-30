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

    public Optional<工程の標準> 探す(製品コード 製品, int 工順) {
        return 値.stream().filter(一つ -> 一つ.製品().equals(製品) && 一つ.工順() == 工順).findFirst();
    }

    public 工程の標準一覧 製品の工程(製品コード 製品) {
        return new 工程の標準一覧(値.stream().filter(一つ -> 一つ.製品().equals(製品)).toList());
    }

    /** 設備候補のある工程が 1 つもないか、1 日の加工数が決まっていない工程がある製品は、負荷を出しきれない。 */
    public boolean 計算できない(製品コード 製品) {
        List<工程の標準> 設備のある工程 = 製品の工程(製品).値().stream().filter(一つ -> 一つ.設備() != null).toList();
        return 設備のある工程.isEmpty() || 設備のある工程.stream().anyMatch(一つ -> 一つ.加工数() == null);
    }
}
