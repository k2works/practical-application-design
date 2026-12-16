package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;

/** 販売ごとの明細の出力が、出せる行数（上限）を超えた。画面から開いたときは、売上の画面で案内する。 */
public class 出力の上限を超えた extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    public 出力の上限を超えた(int 上限) {
        super(String.format("出力する行が %,d 行を超えます。期間を狭めてください", 上限));
    }
}
