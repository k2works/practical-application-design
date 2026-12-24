package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;

/**
 * 同時の更新。同じロットに、ほかの操作が先に書いたとき。利用者は、もう一度お試しください。
 */
public class 同時の更新 extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 同時の更新(Throwable 原因) {
        super("同時に別の操作がありました。もう一度お試しください", 原因);
    }
}
