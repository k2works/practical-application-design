package com.example.salesmanagement.customer.presentation;

import com.example.salesmanagement.customer.application.検索された顧客;

/** 検索結果の 1 行。候補の表示に、最終来店日を足す。 */
public record 検索候補の表示(候補の表示 基本, String 最終来店日) {

    private static final String 来店なし = "来店なし";

    static 検索候補の表示 から(検索された顧客 見つかった) {
        return new 検索候補の表示(候補の表示.から(見つかった.顧客()), 見つかった.最終来店日().map(Object::toString).orElse(来店なし));
    }
}
