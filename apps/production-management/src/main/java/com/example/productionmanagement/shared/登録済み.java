package com.example.productionmanagement.shared;

/** 先に登録された内容と食い違う操作。画面には、登録済みの内容を合わせて示す。 */
public class 登録済み extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 登録済み(String 理由) {
        super(理由);
    }

    /** 同じ要求の番号で、違う内容が届いた。 */
    public static 登録済み 違う内容() {
        return new 登録済み("この登録は、すでに別の内容で受け付けています。登録済みの内容を確かめてください");
    }
}
