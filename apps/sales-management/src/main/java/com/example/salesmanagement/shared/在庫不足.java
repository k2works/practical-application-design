package com.example.salesmanagement.shared;

/**
 * 在庫が足りず、引き当てられない。業務ルール違反の一種で、呼ぶ側が「対象外」ではなく「待ち」として扱えるよう、
 * ほかの違反と見分けるために分ける（EC の一括引当は、足りると見たあとの同時の引当で足りなくなった注文を、引当待ちにする）。
 */
public class 在庫不足 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 在庫不足(String 理由) {
        super(理由);
    }
}
