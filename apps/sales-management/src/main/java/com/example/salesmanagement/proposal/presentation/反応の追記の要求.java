package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の記録;

/** 反応を追記する要求。 */
public record 反応の追記の要求(String reaction, String memo) {

    public 反応の記録 記録() {
        return new 反応の記録(反応.名称から(reaction), memo);
    }
}
