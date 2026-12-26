package com.example.productionmanagement.master.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/** 1 つの工程に属する設備。 */
@AggregateRoot
public record 設備(@Identity 設備コード コード, 設備の内容 内容, 利用の状態 状態) {

    public static 設備 新しく作る(設備コード コード, 設備の内容 内容) {
        return new 設備(コード, 内容, 利用の状態.最初);
    }

    public String 名称() {
        return 内容.名称();
    }

    /** 無効な設備は、すでに割り当ててある工程でだけ、そのまま使える。 */
    boolean 割り当てられる(工程コード 工程, 設備コード いまの設備) {
        return 内容.工程().equals(工程) && (!状態.停止中() || コード.equals(いまの設備));
    }
}
