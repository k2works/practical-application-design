package com.example.productionmanagement.metrics.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 日ごとの、設備別の加工数と段取時間。 */
@ValueObject
public record 工程実績日報(List<日報の行> 値) {

    public 工程実績日報 {
        値 = List.copyOf(値);
    }

    public int 加工数の合計() {
        return 値.stream().mapToInt(日報の行::加工数).sum();
    }

    public int 段取時間の合計() {
        return 値.stream().filter(行 -> 行.段取時間() != null).mapToInt(日報の行::段取時間).sum();
    }
}
