package com.example.productionmanagement.master.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** すべての金型。 */
@ValueObject
public record 金型一覧(List<金型> 値) {

    public 金型一覧 {
        値 = List.copyOf(値);
    }

    /** 使用金型の名称。決めていない、または台帳にない金型は空にする。 */
    public String 名称(金型コード コード) {
        return 値.stream().filter(金型 -> 金型.コード().equals(コード)).map(金型::名称).findFirst().orElse("");
    }

    boolean 含む(金型コード コード) {
        return 値.stream().anyMatch(金型 -> 金型.コード().equals(コード));
    }
}
