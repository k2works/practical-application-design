package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 訂正要求の重複。
 * ほかの仕訳を訂正した要求 ID が届いた。
 */
public class 訂正要求の重複 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    private static final String 説明 = "同じ訂正要求で、ほかの仕訳を訂正しています。";

    public 訂正要求の重複() {
        super(説明);
    }

    public 訂正要求の重複(Throwable 原因) {
        super(説明, 原因);
    }
}
