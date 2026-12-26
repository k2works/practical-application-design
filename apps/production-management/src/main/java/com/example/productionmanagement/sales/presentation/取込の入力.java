package com.example.productionmanagement.sales.presentation;

import com.example.productionmanagement.sales.domain.取込方式;
import java.util.Objects;

/** 取込の確定で届く項目。 */
public record 取込の入力(String customer, String requestId, Boolean diffOnly) {

    public 取込の入力 {
        customer = Objects.requireNonNullElse(customer, "");
        requestId = Objects.requireNonNullElse(requestId, "");
    }

    取込方式 方式() {
        return Boolean.TRUE.equals(diffOnly) ? 取込方式.差分のみ : 取込方式.全件;
    }
}
