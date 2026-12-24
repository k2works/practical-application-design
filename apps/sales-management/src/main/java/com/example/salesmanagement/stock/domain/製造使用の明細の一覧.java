package com.example.salesmanagement.stock.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 製造使用の明細の並び。完成入庫で使った原料のロットを、順に持つ。0 件でもよい。
 */
@ValueObject
public record 製造使用の明細の一覧(List<製造使用の明細> 明細) {

    public 製造使用の明細の一覧 {
        明細 = List.copyOf(明細);
    }
}
