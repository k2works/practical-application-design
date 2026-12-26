package com.example.productionmanagement.shipping.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷明細ごとの、納品した数の並び。 */
@ValueObject
public record 出荷明細の実績一覧(List<出荷明細の実績> 値) {

    public 出荷明細の実績一覧 {
        値 = List.copyOf(値);
    }
}
