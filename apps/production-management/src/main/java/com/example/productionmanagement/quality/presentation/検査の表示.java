package com.example.productionmanagement.quality.presentation;

import com.example.productionmanagement.master.domain.担当者;
import com.example.productionmanagement.master.domain.担当者一覧;
import com.example.productionmanagement.quality.domain.検査;

/** 登録済みの検査の内容。 */
public record 検査の表示(String number, String date, int passed, int failed, String inspector) {

    static 検査の表示 作る(検査 検査, 担当者一覧 選択肢) {
        return new 検査の表示(検査.番号().値(), 検査.検査日().toString(), 検査.内容().数().合格(), 検査.内容().数().不合格(),
                検査者の名前(検査, 選択肢));
    }

    /** 登録した後に止めた担当者は、コードで示す。 */
    private static String 検査者の名前(検査 検査, 担当者一覧 選択肢) {
        return 選択肢.値().stream()
                .filter(一人 -> 一人.コード().equals(検査.内容().検査者()))
                .findFirst()
                .map(担当者::氏名)
                .orElseGet(() -> 検査.内容().検査者().値());
    }
}
