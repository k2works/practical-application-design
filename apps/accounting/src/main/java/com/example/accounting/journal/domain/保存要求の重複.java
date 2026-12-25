package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 保存要求の重複。
 * 同じ保存要求が、同時に保存された。
 */
public class 保存要求の重複 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 保存要求の重複(Throwable 原因) {
        super("同じ保存要求が、すでに保存されています。", 原因);
    }
}
