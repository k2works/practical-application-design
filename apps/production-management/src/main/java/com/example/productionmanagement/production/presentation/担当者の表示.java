package com.example.productionmanagement.production.presentation;

import com.example.productionmanagement.master.domain.担当者;

/** 実績を入れるときに選ぶ担当者。 */
public record 担当者の表示(String code, String name) {

    static 担当者の表示 作る(担当者 担当者) {
        return new 担当者の表示(担当者.コード().値(), 担当者.氏名());
    }
}
