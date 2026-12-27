package com.example.salesmanagement.ecorder.application;

import java.util.List;

/** 梱包一覧（出荷指示済の注文）。 */
public record 梱包の一覧(List<梱包の注文> 並び) {

    public 梱包の一覧 {
        並び = List.copyOf(並び);
    }

    public boolean 空か() {
        return 並び.isEmpty();
    }
}
