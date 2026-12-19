package com.example.salesmanagement.product.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ギフトセットに詰める明細の集まり。登録した順。
 */
@ValueObject
public record 構成明細の一覧(List<構成明細> 明細) {

    public 構成明細の一覧 {
        明細 = List.copyOf(明細);
    }
}
