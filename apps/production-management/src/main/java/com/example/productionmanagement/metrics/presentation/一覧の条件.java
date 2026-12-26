package com.example.productionmanagement.metrics.presentation;

import com.example.productionmanagement.metrics.domain.受注の条件;
import com.example.productionmanagement.metrics.domain.状態の絞り込み;
import com.example.productionmanagement.metrics.domain.納期の範囲;
import java.util.Objects;

/** 受注一覧の画面で選ばれた条件。送られなかった項目は、空として扱う。 */
public record 一覧の条件(String customer, String product, String from, String to, String status) {

    public 一覧の条件 {
        customer = Objects.requireNonNullElse(customer, "");
        product = Objects.requireNonNullElse(product, "");
        from = Objects.requireNonNullElse(from, "");
        to = Objects.requireNonNullElse(to, "");
        status = Objects.requireNonNullElse(status, "");
    }

    受注の条件 条件() {
        return new 受注の条件(customer, product, 納期の範囲.読む(from, to), 状態の絞り込み.選ぶ(status));
    }
}
