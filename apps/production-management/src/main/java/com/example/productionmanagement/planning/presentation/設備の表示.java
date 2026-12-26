package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.設備;

/** 工程で選べる設備。 */
public record 設備の表示(String code, String name) {

    static 設備の表示 作る(設備 設備) {
        return new 設備の表示(設備.コード().値(), 設備.名称() + (設備.状態().停止中() ? "（無効）" : ""));
    }
}
