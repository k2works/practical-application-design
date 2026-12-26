package com.example.productionmanagement.planning.presentation;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.planning.domain.不足分;

/** 製品ごとの受注残と不足数。 */
public record 不足分の表示(
        String code, String name, long backlog, long available, long planned, long shortage, String deliveryDate) {

    static 不足分の表示 作る(不足分 不足, 製品一覧 製品) {
        return new 不足分の表示(不足.製品コード().値(), 製品.選ぶ(不足.製品コード()).内容().名称().値(),
                不足.受注残(), 不足.未引当在庫(), 不足.計画中(), 不足.不足数(), 不足.最早納期().toString());
    }
}
