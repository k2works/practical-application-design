package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.標準工程;
import java.util.List;
import java.util.stream.IntStream;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットの工程。工順に並ぶ。 */
@ValueObject
public record ロット工程一覧(List<ロット工程> 値) {

    public ロット工程一覧 {
        値 = List.copyOf(値);
    }

    /** 標準工程の並びを写す。 */
    static ロット工程一覧 作る(標準工程 標準工程) {
        List<工程コード> 並び = 標準工程.値();
        return new ロット工程一覧(IntStream.range(0, 並び.size())
                .mapToObj(位置 -> new ロット工程(位置 + 1, 並び.get(位置)))
                .toList());
    }
}
