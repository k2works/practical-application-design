package com.example.productionmanagement.shipping.presentation;

import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shipping.domain.納品実績;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** 納品実績として、画面から送られた値。 */
public record 納品の入力(String request, String shippedOn, String deliveredOn) {

    public 納品の入力 {
        request = Objects.requireNonNullElse(request, "");
        shippedOn = Objects.requireNonNullElse(shippedOn, "");
        deliveredOn = Objects.requireNonNullElse(deliveredOn, "");
    }

    static 納品の入力 既定(LocalDate 今日) {
        return new 納品の入力(UUID.randomUUID().toString(), 今日.toString(), 今日.toString());
    }

    /** 断ったときは何も記録していないので、要求の番号を新しくする。 */
    納品の入力 入れ直す() {
        return new 納品の入力(UUID.randomUUID().toString(), shippedOn, deliveredOn);
    }

    納品実績 実績() {
        return new 納品実績(new 入力の文字列("出荷日", shippedOn).日付(), new 入力の文字列("納品日", deliveredOn).日付(),
                確定要求ID.読む(request));
    }
}
