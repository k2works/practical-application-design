package com.example.productionmanagement.sales.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 重複の可能性があると示し、利用者が追加の受注だと確かめた受注明細の番号。 */
@ValueObject
public record 確かめた重複(List<String> 値) {

    public 確かめた重複 {
        値 = List.copyOf(値);
    }
}
