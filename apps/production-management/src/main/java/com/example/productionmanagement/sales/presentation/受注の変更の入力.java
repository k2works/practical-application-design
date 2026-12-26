package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.sales.application.受注の値;
import com.example.productionmanagement.sales.domain.受注数量;
import com.example.productionmanagement.shared.入力の文字列;
import java.util.Objects;

/** 受注の変更の画面で送る値。opened で始まる項目は、画面を開いたときの値。 */
public record 受注の変更の入力(String quantity, String deliveryDate, String openedQuantity, String openedDate) {

    public 受注の変更の入力 {
        quantity = Objects.requireNonNullElse(quantity, "");
        deliveryDate = Objects.requireNonNullElse(deliveryDate, "");
        openedQuantity = Objects.requireNonNullElse(openedQuantity, "");
        openedDate = Objects.requireNonNullElse(openedDate, "");
    }

    受注の値 新しい値() {
        return 値(quantity, deliveryDate);
    }

    受注の値 開いたときの値() {
        return 値(openedQuantity, openedDate);
    }

    private static 受注の値 値(String 数量, String 納期) {
        return new 受注の値(受注数量.読む(数量).値(), new 入力の文字列("納品指定日", 納期).日付());
    }
}
