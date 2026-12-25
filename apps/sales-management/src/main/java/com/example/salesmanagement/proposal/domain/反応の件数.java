package com.example.salesmanagement.proposal.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 提案への現在の反応（追記の最後）の件数。顧客は含まない（US-29）。 */
@ValueObject
public record 反応の件数(int 喜んだ, int ふつう, int 合わなかった, int 未確認) {

    public int 合計() {
        return 喜んだ + ふつう + 合わなかった + 未確認;
    }
}
