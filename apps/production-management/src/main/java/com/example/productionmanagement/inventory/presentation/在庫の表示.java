package com.example.productionmanagement.inventory.presentation;

import com.example.productionmanagement.inventory.domain.製品別在庫;
import com.example.productionmanagement.master.domain.製品一覧;

/** 1 つの製品の在庫。 */
public record 在庫の表示(String code, String name, int quantity, int allocated, int available, String lastMovedOn) {

    static 在庫の表示 作る(製品別在庫 在庫, 製品一覧 製品) {
        return new 在庫の表示(在庫.製品().値(), 製品.選ぶ(在庫.製品()).内容().名称().値(), 在庫.在庫数(), 在庫.引当済数(),
                在庫.未引当数(), 在庫.最終入出庫日().toString());
    }
}
