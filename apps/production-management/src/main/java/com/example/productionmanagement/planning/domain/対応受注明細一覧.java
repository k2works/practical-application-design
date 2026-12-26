package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.Comparator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロットが応える受注明細。押さえる順をそろえるために、番号の順に並べる。空なら、見込だけのロット。 */
@ValueObject
public record 対応受注明細一覧(List<対応受注明細> 値) {

    public 対応受注明細一覧 {
        値 = List.copyOf(値.stream()
                .sorted(Comparator.comparing(対応受注明細::番号, Comparator
                        .comparing((受注明細番号 番号) -> 番号.受注番号().値()).thenComparing(受注明細番号::行番号)))
                .toList());
    }

    public int 合計() {
        return 値.stream().mapToInt(対応受注明細::対応数量).sum();
    }
}
