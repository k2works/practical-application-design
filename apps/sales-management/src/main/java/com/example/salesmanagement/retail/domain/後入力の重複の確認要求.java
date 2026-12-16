package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;

/**
 * 控え番号のない後入力が、すでにある販売と日時と合計が同じだった。重複でなければ、承知した上でもう一度入力する。
 * 画面は、この型で、確認の欄を出すかどうかを決める（メッセージの文言には頼らない）。
 */
public class 後入力の重複の確認要求 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 後入力の重複の確認要求() {
        super("日時と合計が同じ後入力の販売がすでにあります。重複でなければ「それでも入力する」を選んでください");
    }
}
