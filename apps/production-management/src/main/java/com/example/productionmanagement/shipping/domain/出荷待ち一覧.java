package com.example.productionmanagement.shipping.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷の指示を待っている受注明細。納期の早い順に並ぶ。 */
@ValueObject
public record 出荷待ち一覧(List<出荷待ち> 値) {

    public 出荷待ち一覧 {
        値 = List.copyOf(値);
    }
}
