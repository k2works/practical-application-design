package com.example.productionmanagement.export.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 出力する期間。両端の日を含む。 */
@ValueObject
public record 出力の期間(LocalDate 開始, LocalDate 終了) {

    public 出力の期間 {
        if (終了.isBefore(開始)) {
            throw new 業務ルール違反("開始日は、終了日以前にしてください");
        }
    }
}
