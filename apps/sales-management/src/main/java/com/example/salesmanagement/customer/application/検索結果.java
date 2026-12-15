package com.example.salesmanagement.customer.application;

import java.util.List;

/** 顧客の検索結果。 */
public record 検索結果(List<検索された顧客> 候補) {

    public 検索結果 {
        候補 = List.copyOf(候補);
    }
}
