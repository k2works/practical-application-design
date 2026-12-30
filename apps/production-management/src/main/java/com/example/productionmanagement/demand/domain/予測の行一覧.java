package com.example.productionmanagement.demand.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 販売予測ファイルの行の並び。 */
@ValueObject
public record 予測の行一覧(List<予測の行> 値) {

    public 予測の行一覧 {
        値 = List.copyOf(値);
    }
}
