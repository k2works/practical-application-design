package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 実際に出荷した日と、納品した日。 */
@ValueObject
public record 納品実績(LocalDate 出荷日, LocalDate 納品日, 確定要求ID 要求) {
}
