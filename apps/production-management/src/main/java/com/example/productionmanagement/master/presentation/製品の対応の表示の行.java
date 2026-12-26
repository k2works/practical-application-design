package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の対応;
import com.example.productionmanagement.master.domain.製品一覧;

/** 顧客別製品コードの一覧の 1 行。 */
public record 製品の対応の表示の行(String clientCode, String product) {

    static 製品の対応の表示の行 作る(製品の対応 対応, 製品一覧 製品) {
        return new 製品の対応の表示の行(対応.顧客側().値(),
                対応.製品().値() + " " + 製品.選ぶ(対応.製品()).内容().名称().値());
    }
}
