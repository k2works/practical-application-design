package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.発注方式;
import com.example.productionmanagement.master.domain.納期条件;
import com.example.productionmanagement.master.domain.納期条件区分;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客の内容;
import com.example.productionmanagement.master.domain.顧客区分;
import java.util.Objects;

/** 顧客の画面で入力された発注条件。送られなかった項目は、空として扱う。既定の納品先は、変更の画面だけから送られる。 */
public record 顧客の入力(
        String name, String category, String orderMethod, String deliveryTerm, String days, Integer destination,
        Integer version) {

    static final 顧客の入力 最初の値 = new 顧客の入力("", "", "", "", "", 0, 0);

    public 顧客の入力 {
        name = Objects.requireNonNullElse(name, "");
        category = Objects.requireNonNullElse(category, "");
        orderMethod = Objects.requireNonNullElse(orderMethod, "");
        deliveryTerm = Objects.requireNonNullElse(deliveryTerm, "");
        days = Objects.requireNonNullElse(days, "");
        destination = Objects.requireNonNullElse(destination, 0);
        version = Objects.requireNonNullElse(version, 0);
    }

    static 顧客の入力 いまの値(顧客 顧客) {
        顧客の内容 内容 = 顧客.内容();
        return new 顧客の入力(内容.名称(), 内容.区分().name(), 内容.方式().name(), 内容.納期().区分().name(),
                納品先の入力.日数の文字列(内容.納期().納期日数()), 顧客.既定の番号(), 顧客.版());
    }

    顧客の内容 内容() {
        return new 顧客の内容(name, 顧客区分.選ぶ(category), 発注方式.選ぶ(orderMethod),
                new 納期条件(納期条件区分.選ぶ(deliveryTerm), 納品先の入力.任意の日数("納期日数", days)));
    }
}
