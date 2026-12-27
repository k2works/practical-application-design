package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.master.domain.顧客コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 1 つの受注にまとめる単位。顧客、納品先、受注日が同じ行は、同じ受注になる。 */
@ValueObject
public record 移行受注の宛先(顧客コード 顧客, int 納品先番号, LocalDate 受注日) {
}
