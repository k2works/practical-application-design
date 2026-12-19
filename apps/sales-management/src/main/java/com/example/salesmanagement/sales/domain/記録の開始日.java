package com.example.salesmanagement.sales.domain;

import java.time.LocalDate;
import java.time.Month;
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

    /** 期間の開始の年の、1 つ前の年の 12 月が、1 日から記録にあるか。なければ、その月と比べられない。 */
    public boolean 前の年の十二月がそろうか(集計期間 期間) {
        return !日.isAfter(LocalDate.of(期間.開始().getYear() - 1, Month.DECEMBER, 1));
    }
}
