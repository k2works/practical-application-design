package com.example.salesmanagement.stock.domain;

import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 帳簿の行の並び。保管場所の、残数が 1 以上のロット。
 */
@ValueObject
public record 帳簿の一覧(List<帳簿の行> 行) {

    public 帳簿の一覧 {
        行 = List.copyOf(行);
    }

    public Optional<帳簿の行> ロットで探す(ロット番号 ロット) {
        return 行.stream().filter(一つ -> 一つ.ロット().equals(ロット)).findFirst();
    }
}
