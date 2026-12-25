package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 起票日の誤り。
 * 画面は、理由を起票日の欄の近くに示す。
 */
public class 起票日の誤り extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 起票日の誤り(String 文) {
        super(文);
    }

    public 起票日の誤り(String 文, Throwable 原因) {
        super(文, 原因);
    }
}
