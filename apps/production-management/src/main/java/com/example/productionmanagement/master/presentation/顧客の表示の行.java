package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客の内容;

/** 顧客の一覧の 1 行。 */
public record 顧客の表示の行(
        String code, String name, String category, String orderMethod, String deliveryTerm, String destination) {

    static 顧客の表示の行 作る(顧客 顧客) {
        顧客の内容 内容 = 顧客.内容();
        return new 顧客の表示の行(顧客.コード().値(), 内容.名称(), 内容.区分().name(), 内容.方式().name(),
                内容.納期().説明(), 顧客.既定の納品先().名称());
    }
}
