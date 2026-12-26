package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;

/** 画面から「受注番号/行」で届く、受注明細の指定。 */
final class 受注明細の入力 {

    private 受注明細の入力() {
    }

    static 受注明細番号 読む(String 値) {
        String[] 部分 = 値.split("/", 2);
        if (部分.length != 2 || !部分[1].matches("\\d{1,9}")) {
            throw new 業務ルール違反("受注明細を選び直してください");
        }
        return new 受注明細番号(new 受注番号(部分[0]), Integer.parseInt(部分[1]));
    }
}
