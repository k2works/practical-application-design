package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;

/** 同じ内容のファイルが、先に取り込まれた。 */
public class 取込の重複 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 取込の重複(Throwable 原因) {
        super("同じ内容のファイルは取り込み済みです。", 原因);
    }
}
