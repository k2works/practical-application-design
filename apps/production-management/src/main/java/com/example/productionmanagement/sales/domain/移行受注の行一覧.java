package com.example.productionmanagement.sales.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 移行する受注残の行の並び。 */
@ValueObject
public record 移行受注の行一覧(List<移行受注の行> 値) {

    public 移行受注の行一覧 {
        値 = List.copyOf(値);
    }

    public int 数量の合計() {
        return 値.stream().mapToInt(行 -> 行.数量().値()).sum();
    }
}
