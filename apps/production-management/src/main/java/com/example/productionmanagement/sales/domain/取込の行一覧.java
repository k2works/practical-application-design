package com.example.productionmanagement.sales.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** ファイルの行の並び。 */
@ValueObject
public record 取込の行一覧(List<取込の行> 値) {

    public 取込の行一覧 {
        値 = List.copyOf(値);
    }
}
