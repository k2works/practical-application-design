package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 訂正理由。
 * なぜ訂正したかを、後から追えるように必ず残す（US-11）。
 */
@ValueObject
public record 訂正理由(String 値) {

    private static final int 最大の文字数 = 200;

    public 訂正理由 {
        値 = 値 == null ? "" : 値.strip();
        if (値.isEmpty() || 値.codePointCount(0, 値.length()) > 最大の文字数) {
            throw new 業務ルール違反("訂正の理由を、200 文字以内で入力してください。");
        }
    }
}
