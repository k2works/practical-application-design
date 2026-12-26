package com.example.productionmanagement.planning.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 前の版との違いの集まり。 */
@ValueObject
public record 計画差分(List<計画差分の行> 値) {

    public 計画差分 {
        値 = List.copyOf(値);
    }

    boolean 変えた(ロット番号 ロット, int 工順) {
        return 値.stream().anyMatch(行 -> 行.区分() != 差分区分.削除
                && 行.対象().ロット番号().equals(ロット) && 行.対象().工順() == 工順);
    }
}
