package com.example.productionmanagement.planning.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 計画の版の中身。ロット番号と工順の順に並ぶ。 */
@ValueObject
public record 計画行一覧(List<計画行> 値) {

    public 計画行一覧 {
        値 = List.copyOf(値);
    }

    public int ロット数() {
        return (int) 値.stream().map(計画行::ロット番号).distinct().count();
    }
}
