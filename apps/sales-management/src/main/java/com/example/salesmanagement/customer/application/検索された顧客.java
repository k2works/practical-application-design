package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.顧客;
import java.time.LocalDate;
import java.util.Optional;

/** 検索で見つかった顧客と、最終来店日。 */
public record 検索された顧客(顧客 顧客, LocalDate 来店日) {

    public Optional<LocalDate> 最終来店日() {
        return Optional.ofNullable(来店日);
    }

    public com.example.salesmanagement.customer.domain.顧客名 顧客名() {
        return 顧客.顧客名();
    }
}
