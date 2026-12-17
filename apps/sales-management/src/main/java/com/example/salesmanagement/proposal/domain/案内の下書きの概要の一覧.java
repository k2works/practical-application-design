package com.example.salesmanagement.proposal.domain;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 下書きの概要の並び。 */
@ValueObject
public record 案内の下書きの概要の一覧(List<案内の下書きの概要> 概要) {

    public 案内の下書きの概要の一覧 {
        概要 = List.copyOf(概要);
    }
}
