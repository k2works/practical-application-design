package com.example.productionmanagement.planning.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Comparator;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 画面で選んだ受注明細。押さえる順をそろえるために、番号の順に並べる。 */
@ValueObject
public record 選んだ受注明細(List<受注明細番号> 値) {

    public 選んだ受注明細 {
        if (値.isEmpty()) {
            throw new 業務ルール違反("引き当てる受注明細を選んでください");
        }
        値 = List.copyOf(値.stream().distinct()
                .sorted(Comparator.comparing((受注明細番号 番号) -> 番号.受注番号().値())
                        .thenComparing(受注明細番号::行番号))
                .toList());
    }
}
