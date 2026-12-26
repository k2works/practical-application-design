package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.日数;
import com.example.productionmanagement.master.domain.納品先;

/** 納品先の一覧の 1 行。納品リードタイムは、決まっていなければ「未定」と示す。 */
public record 納品先の表示の行(int number, String name, String leadTime, boolean usual) {

    static 納品先の表示の行 作る(納品先 納品先, int 既定の番号) {
        String 日数 = 納品先の入力.日数の文字列(納品先.内容().リードタイム());
        return new 納品先の表示の行(納品先.番号(), 納品先.名称(), 日数.isEmpty() ? "未定" : 日数 + " 日",
                納品先.番号() == 既定の番号);
    }
}
