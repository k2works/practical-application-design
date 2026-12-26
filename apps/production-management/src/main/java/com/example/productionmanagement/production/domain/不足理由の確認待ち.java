package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.shared.業務ルール違反;

/** 加工数が予定より少ないのに、理由が選ばれていない。 */
public class 不足理由の確認待ち extends 業務ルール違反 {

    private static final long serialVersionUID = 1L;

    不足理由の確認待ち(int 期待数量, int 不足) {
        super("加工数が予定の " + 期待数量 + " 個より " + 不足 + " 個少なくなっています。不足の理由を選んで登録してください");
    }
}
