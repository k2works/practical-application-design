package com.example.salesmanagement.stock.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 在庫の一覧。照会の結果で、期限の近い順に並ぶ。
 */
@ValueObject
public record 在庫の一覧(List<在庫の行> 行) {

    public 在庫の一覧 {
        行 = List.copyOf(行);
    }

    public boolean 空() {
        return 行.isEmpty();
    }
}
