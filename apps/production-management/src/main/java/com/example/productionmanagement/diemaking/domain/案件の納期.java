package com.example.productionmanagement.diemaking.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** デザイン図の受領日と、希望納期。金型製作期間は、受領日から数える。 */
@ValueObject
public record 案件の納期(LocalDate 受領日, LocalDate 希望納期) {

    public 案件の納期 {
        if (希望納期.isBefore(受領日)) {
            throw new 業務ルール違反("希望納期は、受領日より後にしてください");
        }
    }
}
