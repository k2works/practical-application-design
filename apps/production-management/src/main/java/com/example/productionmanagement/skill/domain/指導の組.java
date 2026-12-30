package com.example.productionmanagement.skill.domain;

import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 習う人と、教える人。 */
@ValueObject
public record 指導の組(担当者コード 担当, 担当者コード 指導者) {

    public 指導の組 {
        if (担当.equals(指導者)) {
            throw new 業務ルール違反("指導者は、習う人とは別の人を選んでください");
        }
    }
}
