package com.example.accounting.journal.presentation;

import com.example.accounting.journal.domain.確定要求ID;

/**
 * 確定の入力。
 */
public record 確定の入力(String requestId) {

    確定要求ID 要求() {
        return new 確定要求ID(requestId);
    }
}
