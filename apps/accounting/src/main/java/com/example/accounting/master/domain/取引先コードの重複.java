package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 取引先コードの重複。
 */
public class 取引先コードの重複 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 取引先コードの重複(取引先コード コード, Throwable 原因) {
        super("コード %s は、すでに登録されています。別のコードを入力してください。".formatted(コード.値()), 原因);
    }
}
