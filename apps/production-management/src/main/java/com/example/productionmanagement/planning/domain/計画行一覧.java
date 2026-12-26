package com.example.productionmanagement.planning.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 計画の版の中身。ロット番号と工順の順に並ぶ。 */
@ValueObject
public record 計画行一覧(List<計画行> 値) {

    public 計画行一覧 {
        値 = List.copyOf(値);
    }

    boolean 含まない(ロット番号 ロット, int 工順) {
        return 値.stream().noneMatch(行 -> 行.ロット番号().equals(ロット) && 行.工順() == 工順);
    }

    public int ロット数() {
        return (int) 値.stream().map(計画行::ロット番号).distinct().count();
    }
}
