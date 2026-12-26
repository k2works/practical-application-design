package com.example.productionmanagement.planning.domain;

import java.util.List;
import java.util.function.UnaryOperator;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つのロットの、工程ごとの予定。工順に並び、足りない分は未定とみなす。 */
@ValueObject
public record ロットの予定(List<工程の予定> 値) {

    public static final ロットの予定 未定 = new ロットの予定(List.of());

    public ロットの予定 {
        値 = List.copyOf(値);
    }

    /** 段取順が空いている工程に、順番を付ける。 */
    public ロットの予定 段取順を補う(UnaryOperator<工程の予定> 付け方) {
        return new ロットの予定(値.stream().map(予定 -> 予定.段取順を待つ() ? 付け方.apply(予定) : 予定).toList());
    }

    工程の予定 工順の(int 工順) {
        return 工順 <= 値.size() ? 値.get(工順 - 1) : 工程の予定.未定;
    }
}
