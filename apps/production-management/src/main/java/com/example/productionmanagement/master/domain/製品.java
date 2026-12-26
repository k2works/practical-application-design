package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 製品。受注、計画、在庫の起点になる。 */
@AggregateRoot
public record 製品(@Identity 製品コード コード, 製品の内容 内容, 利用の状態 状態) {

    public static 製品 新しく作る(製品コード コード, 製品の内容 内容) {
        return new 製品(コード, 内容, 利用の状態.最初);
    }
}
