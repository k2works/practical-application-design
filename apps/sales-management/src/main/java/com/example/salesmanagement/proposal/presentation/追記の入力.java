package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の記録;

/** 画面から送る反応の追記。 */
public record 追記の入力(String customer, String reaction, String memo) {

    public 反応の記録 記録() {
        return new 反応の記録(反応.名称から(reaction), memo);
    }
}
