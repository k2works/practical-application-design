package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.master.domain.設備の内容;

/** 設備の一覧の 1 行。 */
public record 設備の表示の行(String code, String name, String process, boolean setup, boolean stopped) {

    static 設備の表示の行 作る(設備 設備, 工程一覧 工程) {
        設備の内容 内容 = 設備.内容();
        return new 設備の表示の行(設備.コード().値(), 内容.名称(), 工程.名称(内容.工程()), 内容.段取あり(),
                設備.状態().停止中());
    }
}
