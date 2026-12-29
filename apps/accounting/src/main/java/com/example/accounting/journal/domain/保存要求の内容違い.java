package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 保存要求の内容違い。
 * 保存済みの下書きと同じ保存要求 ID で、違う内容が届いた。
 */
public class 保存要求の内容違い extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 保存要求の内容違い() {
        super("この入力は、別の内容ですでに保存されています。新しい仕訳として入力し直してください。");
    }

    public 保存要求の内容違い(String 理由) {
        super(理由);
    }
}
