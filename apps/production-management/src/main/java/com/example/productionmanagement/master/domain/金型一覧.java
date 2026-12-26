package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** すべての金型。 */
@ValueObject
public record 金型一覧(List<金型> 値) {

    public 金型一覧 {
        値 = List.copyOf(値);
    }

    boolean 含む(金型コード コード) {
        return 値.stream().anyMatch(金型 -> 金型.コード().equals(コード));
    }
}
