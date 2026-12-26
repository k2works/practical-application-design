package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.sales.domain.受注数量;
import com.example.productionmanagement.sales.domain.明細の内容;
import com.example.productionmanagement.sales.domain.納品指定日;

/** 受注登録の画面の、1 行分の入力。 */
public record 明細の入力行(String product, String quantity, String deliveryDate) {

    static final 明細の入力行 空 = new 明細の入力行("", "", "");

    boolean 入力がある() {
        return !(product + quantity + deliveryDate).isBlank();
    }

    明細の内容 内容(製品一覧 選べる製品) {
        return new 明細の内容(選べる製品.選ぶ(new 製品コード(product)).コード(),
                受注数量.読む(quantity), 納品指定日.読む(deliveryDate));
    }
}
