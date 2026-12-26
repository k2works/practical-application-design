package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.shared.確定要求ID;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出荷を指示する人が決める内容。 */
@ValueObject
public record 指示の内容(LocalDate 出荷予定日, boolean 遅れを承知, 確定要求ID 要求) {
}
