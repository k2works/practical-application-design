package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.sales.domain.受注の内容;
import com.example.productionmanagement.sales.domain.受注数量;
import com.example.productionmanagement.sales.domain.納品指定日;
import java.util.Objects;

/** 受注登録の画面で入力された値。送られなかった項目は、空として扱う。 */
public record 受注の入力(String customer, String product, String quantity, String deliveryDate) {

    public 受注の入力 {
        customer = Objects.requireNonNullElse(customer, "");
        product = Objects.requireNonNullElse(product, "");
        quantity = Objects.requireNonNullElse(quantity, "");
        deliveryDate = Objects.requireNonNullElse(deliveryDate, "");
    }

    顧客コード 顧客コード() {
        return new 顧客コード(customer);
    }

    受注の内容 内容(製品一覧 選べる製品) {
        return new 受注の内容(選べる製品.選ぶ(new 製品コード(product)).コード(),
                受注数量.読む(quantity), 納品指定日.読む(deliveryDate));
    }
}
