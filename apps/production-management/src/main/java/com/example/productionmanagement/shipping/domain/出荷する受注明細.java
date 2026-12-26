package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.ValueObject;

/** 一つの出荷で送る受注明細。 */
@ValueObject
public record 出荷する受注明細(List<受注明細番号> 値) {

    public 出荷する受注明細 {
        値 = List.copyOf(値);
    }

    public boolean 同じ組である(List<受注明細番号> 相手) {
        return Set.copyOf(値).equals(Set.copyOf(相手));
    }

    public String 表記() {
        return 値.stream().map(番号 -> "%s の %d 行目".formatted(番号.受注番号().値(), 番号.行番号()))
                .collect(Collectors.joining("、"));
    }
}
