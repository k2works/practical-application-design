package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の記録;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** 画面から送る反応の追記。 */
public record 追記の入力(String customer, String reaction, String memo, String requestId) {

    /**
     * 提案ごとの追記要求 ID。画面は 1 ページに複数の提案の追記の欄を持ち、フォームの要求 ID を共有するので、
     * 提案番号と合わせて、提案ごとに別の ID にする。要求 ID が空なら、二重送信は防げないが追記はできる。
     */
    public UUID 追記要求ID(String 提案番号) {
        if (requestId == null || requestId.isBlank()) {
            return UUID.randomUUID();
        }
        return UUID.nameUUIDFromBytes((requestId + ":" + 提案番号).getBytes(StandardCharsets.UTF_8));
    }

    public 反応の記録 記録() {
        return new 反応の記録(反応.名称から(reaction), memo);
    }
}
