package com.example.salesmanagement.stock.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 数えた結果の並び。
 */
@ValueObject
public record 数えた結果の一覧(List<数えた結果> 結果) {

    public 数えた結果の一覧 {
        結果 = List.copyOf(結果);
    }

    public Optional<数えた結果> ロットで探す(ロットの鍵 ロット) {
        return 結果.stream().filter(一つ -> 一つ.ロット().equals(ロット)).findFirst();
    }
}
