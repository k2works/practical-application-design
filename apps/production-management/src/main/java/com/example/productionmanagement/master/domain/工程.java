package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 工程。標準工程と、ロットの工程の元になる。 */
@AggregateRoot
public record 工程(@Identity 工程コード コード, 工程の内容 内容, int 版) {

    public static 工程 新しく作る(工程コード コード, 工程の内容 内容) {
        return new 工程(コード, 内容, 1);
    }

    public String 名称() {
        return 内容.名称();
    }
}
