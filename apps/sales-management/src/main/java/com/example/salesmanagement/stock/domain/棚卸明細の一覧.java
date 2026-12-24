package com.example.salesmanagement.stock.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 棚卸明細の並び。
 */
@ValueObject
public record 棚卸明細の一覧(List<棚卸明細> 明細) {

    public 棚卸明細の一覧 {
        明細 = List.copyOf(明細);
    }
}
