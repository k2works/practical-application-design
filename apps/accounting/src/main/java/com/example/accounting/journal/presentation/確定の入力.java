package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.業務ルール違反;

/**
 * 確定の入力。
 */
public record 確定の入力(String requestId, Integer version) {

    int 版() {
        if (version == null) {
            throw new 業務ルール違反("確かめた下書きの版がありません。開き直して確かめてください。");
        }
        return version;
    }

    確定要求ID 要求() {
        return new 確定要求ID(requestId);
    }
}
