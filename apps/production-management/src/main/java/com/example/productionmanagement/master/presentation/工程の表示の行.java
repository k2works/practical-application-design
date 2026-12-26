package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.場所;
import com.example.productionmanagement.master.domain.場所一覧;
import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程の内容;

/** 工程の一覧の 1 行。 */
public record 工程の表示の行(String code, String name, int order, String place) {

    static 工程の表示の行 作る(工程 工程, 場所一覧 場所) {
        工程の内容 内容 = 工程.内容();
        return new 工程の表示の行(工程.コード().値(), 内容.名称(), 内容.順序(), 場所.選ぶ(内容.場所()).名称());
    }
}
