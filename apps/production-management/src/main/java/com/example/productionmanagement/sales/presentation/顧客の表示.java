package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.顧客;
import java.util.List;

/** 選んだ顧客の発注条件。 */
public record 顧客の表示(
        String code, String name, String orderMethod, String deliveryTerm, String destination,
        List<納品先の選択肢> destinations) {

    public 顧客の表示 {
        destinations = List.copyOf(destinations);
    }

    static 顧客の表示 作る(顧客 顧客) {
        return new 顧客の表示(顧客.コード().値(), 顧客.名称(), 顧客.内容().方式().name(),
                顧客.内容().納期().説明(), String.valueOf(顧客.既定の納品先().番号()),
                顧客.納品先().値().stream().map(納品先の選択肢::作る).toList());
    }
}
