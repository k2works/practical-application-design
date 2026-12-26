package com.example.productionmanagement.inventory.presentation;

import com.example.productionmanagement.inventory.domain.在庫の条件;
import com.example.productionmanagement.master.domain.製品区分;
import com.example.productionmanagement.master.domain.顧客コード;
import java.util.Objects;
import java.util.Optional;

/** 画面から届く絞り込みの指定。 */
public record 在庫の絞り込み(String name, String category, String customer) {

    public 在庫の絞り込み {
        name = Objects.requireNonNullElse(name, "");
        category = Objects.requireNonNullElse(category, "");
        customer = Objects.requireNonNullElse(customer, "");
    }

    在庫の条件 条件() {
        return new 在庫の条件(name,
                Optional.of(category).filter(名前 -> !名前.isEmpty()).map(製品区分::選ぶ),
                Optional.of(customer).filter(コード -> !コード.isEmpty()).map(顧客コード::new));
    }
}
