package com.example.productionmanagement.planning.domain;

import java.util.Map;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットごとの、完了を登録した工順。完了がないロットは、持たない。 */
@ValueObject
public record 完了工順一覧(Map<ロット番号, 完了工順> 値) {

    public 完了工順一覧 {
        値 = Map.copyOf(値);
    }

    public 完了工順 ロットの(ロット番号 番号) {
        return 値.getOrDefault(番号, new 完了工順(Set.of()));
    }
}
