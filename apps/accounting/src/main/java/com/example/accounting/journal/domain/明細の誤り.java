package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 明細の誤り。
 * 画面は、理由を該当する行に示す。
 */
public class 明細の誤り extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    private final int 行;
    private final String 本文;

    public 明細の誤り(行番号 番号, String 文) {
        this(番号, 文, null);
    }

    public 明細の誤り(行番号 番号, String 文, Throwable 原因) {
        super("%d 行目：%s".formatted(番号.値(), 文), 原因);
        this.行 = 番号.値();
        this.本文 = 文;
    }

    /** 行の番号を除いた理由。 */
    public String 理由() {
        return 本文;
    }

    public int 該当する行() {
        return 行;
    }
}
