package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.日数;
import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.納品先の内容;
import java.util.Objects;

/** 納品先の画面で入力された値。送られなかった項目は、空として扱う。 */
public record 納品先の入力(String destinationName, String leadTime, Integer version) {

    public 納品先の入力 {
        destinationName = Objects.requireNonNullElse(destinationName, "");
        leadTime = Objects.requireNonNullElse(leadTime, "");
        version = Objects.requireNonNullElse(version, 0);
    }

    static 納品先の入力 空(int 版) {
        return new 納品先の入力("", "", 版);
    }

    static 納品先の入力 いまの値(納品先 納品先, int 版) {
        return new 納品先の入力(納品先.名称(), 日数の文字列(納品先.内容().リードタイム()), 版);
    }

    納品先の内容 内容() {
        return new 納品先の内容(destinationName, 任意の日数("納品リードタイム", leadTime));
    }

    static 日数 任意の日数(String 項目名, String 入力) {
        return 入力.isBlank() ? null : 日数.読む(項目名, 入力);
    }

    static String 日数の文字列(日数 日数) {
        return 日数 == null ? "" : String.valueOf(日数.値());
    }
}
