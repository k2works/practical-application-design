package com.example.salesmanagement.retail.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 記録した販売の明細の識別子。行の順に並ぶ。
 */
@ValueObject
public record 記録した明細(List<Long> 明細ID) {

    public 記録した明細 {
        明細ID = List.copyOf(明細ID);
    }

    public long 行のID(int 行番号) {
        return 明細ID.get(行番号 - 1);
    }
}
