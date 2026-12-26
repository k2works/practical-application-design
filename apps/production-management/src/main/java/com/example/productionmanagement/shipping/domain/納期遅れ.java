package com.example.productionmanagement.shipping.domain;

import com.example.productionmanagement.shared.業務ルール違反;

/** 納期に間に合わない出荷日。利用者が承知すれば、そのまま指示できる。 */
public class 納期遅れ extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 納期遅れ(String 理由) {
        super(理由);
    }
}
