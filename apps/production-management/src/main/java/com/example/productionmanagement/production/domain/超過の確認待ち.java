package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.shared.業務ルール違反;

/** 加工数が予定より多く、超えた分を見込在庫にしてよいかを、まだ確かめていない。 */
public class 超過の確認待ち extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    超過の確認待ち(int 期待数量, int 超過) {
        super("加工数が予定の " + 期待数量 + " 個より " + 超過 + " 個多くなっています。超えた分は見込在庫になります。"
                + "よければ、確認にチェックを付けて登録してください");
    }
}
