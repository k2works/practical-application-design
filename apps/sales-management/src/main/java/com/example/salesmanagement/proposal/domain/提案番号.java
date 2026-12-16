package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 提案を指す番号。採番した値（PR + 年月 + 連番）。 */
@ValueObject
public record 提案番号(String 値) {

    public 提案番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("提案番号がありません");
        }
    }
}
