package com.example.salesmanagement.proposal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 宛名の並び。除外した顧客を除いた、案内の対象から作る。 */
@ValueObject
public record 宛名一覧(List<宛名> 宛名) {

    public 宛名一覧 {
        宛名 = List.copyOf(宛名);
    }

    public int 件数() {
        return 宛名.size();
    }
}
