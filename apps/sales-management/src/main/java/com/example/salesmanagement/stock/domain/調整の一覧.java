package com.example.salesmanagement.stock.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 調整の並び。
 */
@ValueObject
public record 調整の一覧(List<調整> 調整) {

    public 調整の一覧 {
        調整 = List.copyOf(調整);
    }
}
