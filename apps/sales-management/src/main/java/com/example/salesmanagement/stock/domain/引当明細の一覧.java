package com.example.salesmanagement.stock.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 引当明細の並び。 */
@ValueObject
public record 引当明細の一覧(List<引当明細> 明細) {

    public 引当明細の一覧 {
        明細 = List.copyOf(明細);
    }

    public int 合計() {
        return 明細.stream().mapToInt(引当明細::数量).sum();
    }
}
