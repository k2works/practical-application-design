package com.example.salesmanagement.shared;

/**
 * 利用者の役割では許されない操作。業務ルール違反（入力の直し）とは違い、直しても通らない。
 */
public class 権限違反 extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public 権限違反(String 理由) {
        super(理由);
    }
}
