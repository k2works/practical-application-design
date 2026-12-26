package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;

/**
 * 更新の競合。
 */
public class 更新の競合 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 更新の競合() {
        super("他の人が先に更新しました。今の内容を確かめて、もう一度操作してください。");
    }
}
