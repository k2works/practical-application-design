package com.example.productionmanagement.shared;

/** 業務ルールに反する操作。利用者が直せる内容を、業務の言葉で持つ。画面にはこの文をそのまま出す。 */
public class 業務ルール違反 extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public 業務ルール違反(String 理由) {
        super(理由);
    }
}
