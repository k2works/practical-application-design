package com.example.accounting.shared;

/**
 * 業務ルール違反。
 * 文は、利用者が直せる内容を業務の言葉で書き、画面にそのまま出す。
 */
public class 業務ルール違反 extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public 業務ルール違反(String 文) {
        super(文);
    }

    public 業務ルール違反(String 文, Throwable 原因) {
        super(文, 原因);
    }
}
