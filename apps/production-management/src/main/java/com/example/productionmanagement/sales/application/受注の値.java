package com.example.productionmanagement.sales.application;

import com.example.productionmanagement.sales.domain.受注明細;
import java.time.LocalDate;

/** 受注明細の、変えられる値。 */
public record 受注の値(int 数量, LocalDate 納期) {

    boolean 同じ(受注明細 明細) {
        return 数量 == 明細.数量().値() && 納期.equals(明細.納期());
    }
}
