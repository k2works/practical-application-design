package com.example.productionmanagement.demand.domain;

import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットにした数の並び。 */
@ValueObject
public record ロット済一覧(List<ロット済の数> 値) {

    public ロット済一覧 {
        値 = List.copyOf(値);
    }

    public int 数(製品コード 製品, LocalDate 月) {
        return 値.stream().filter(一つ -> 一つ.製品().equals(製品) && 一つ.月().equals(月))
                .mapToInt(ロット済の数::数量).sum();
    }
}
