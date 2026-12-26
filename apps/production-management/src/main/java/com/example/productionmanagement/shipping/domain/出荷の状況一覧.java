package com.example.productionmanagement.shipping.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納品を待っている出荷。出荷予定日の早い順に並ぶ。 */
@ValueObject
public record 出荷の状況一覧(List<出荷の状況> 値) {

    public 出荷の状況一覧 {
        値 = List.copyOf(値);
    }
}
