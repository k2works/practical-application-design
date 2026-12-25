package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.顧客;

/** 画面で選ぶ、コードと名前の組。同じ名前を区別できるように、両方を見せる。 */
public record 選択肢(String code, String name) {

    static 選択肢 作る(顧客 顧客) {
        return new 選択肢(顧客.コード().値(), 顧客.名称());
    }

    static 選択肢 作る(製品 製品) {
        return new 選択肢(製品.コード().値(), 製品.内容().名称().値());
    }
}
