package com.example.accounting.master.domain;

import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.業務ルール違反;

/**
 * 勘定科目コードの重複。
 */
public class 勘定科目コードの重複 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 勘定科目コードの重複(勘定科目コード コード, Throwable 原因) {
        super("コード %s は、すでに登録されています。別のコードを入力してください。".formatted(コード.値()), 原因);
    }
}
