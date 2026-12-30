package com.example.accounting.closing.presentation;

import java.util.Objects;

/** 画面で入力した差し戻しの理由と、社長が見た申請の番号。 */
public record 差し戻しの入力(String reason, int request) {

    public 差し戻しの入力 {
        reason = Objects.requireNonNullElse(reason, "");
    }
}
