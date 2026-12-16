package com.example.salesmanagement.customer.presentation;

/** 顧客登録の入力。画面の文字列のまま持ち、検査は顧客のドメインに任せる。 */
public record 顧客登録の入力(String name, String phone, String memberNumber, String guidance) {

    public 顧客登録の入力 {
        name = name == null ? "" : name;
        phone = phone == null ? "" : phone;
        memberNumber = memberNumber == null ? "" : memberNumber;
        guidance = guidance == null || guidance.isBlank() ? "不可" : guidance;
    }

    static 顧客登録の入力 空() {
        return new 顧客登録の入力("", "", "", "不可");
    }
}
