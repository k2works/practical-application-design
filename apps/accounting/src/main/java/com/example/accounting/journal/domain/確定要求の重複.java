package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 確定要求の重複。
 * ほかの仕訳を確定した要求 ID が届いた。
 */
public class 確定要求の重複 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 確定要求の重複(Throwable 原因) {
        super("この確定要求は、ほかの仕訳の確定に使われています。画面を開き直して、もう一度確定してください。", 原因);
    }
}
