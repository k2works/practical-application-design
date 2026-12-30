package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 計画の開始日と終了日。 */
@ValueObject
public record 育成の期間(LocalDate 開始, LocalDate 終了) {

    public 育成の期間 {
        if (終了.isBefore(開始)) {
            throw new 業務ルール違反("終了日は、開始日以後にしてください");
        }
    }
}
