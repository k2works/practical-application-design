package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の記録;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.UUID;

/** 反応を追記する要求。 */
public record 反応の追記の要求(UUID requestId, String reaction, String memo) {

    public UUID 追記要求ID() {
        if (requestId == null) {
            throw new 業務ルール違反("追記要求 ID がありません");
        }
        return requestId;
    }

    public 反応の記録 記録() {
        return new 反応の記録(反応.名称から(reaction), memo);
    }
}
