package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.納品先;

/** 画面で選ぶ納品先。 */
public record 納品先の選択肢(String number, String name) {

    static 納品先の選択肢 作る(納品先 納品先) {
        return new 納品先の選択肢(String.valueOf(納品先.番号()), 納品先.名称());
    }
}
