package com.example.productionmanagement.quality.presentation;

import com.example.productionmanagement.master.domain.担当者;

/** 検査を登録するときに選ぶ担当者。 */
public record 検査者の表示(String code, String name) {

    static 検査者の表示 作る(担当者 担当者) {
        return new 検査者の表示(担当者.コード().値(), 担当者.氏名());
    }
}
