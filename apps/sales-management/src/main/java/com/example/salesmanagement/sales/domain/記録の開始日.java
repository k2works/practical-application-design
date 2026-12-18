package com.example.salesmanagement.sales.domain;

import java.time.LocalDate;
import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 直営小売の売上の記録がある、最も早い売上日（US-21）。これより前の購入はわからないので、この日に近い期間は、
 * 初めての顧客が多く出る。
 */
@ValueObject
public record 記録の開始日(LocalDate 日) {

    public 記録の開始日 {
        Objects.requireNonNull(日, "記録の開始日は、日付が必要です");
    }
}
