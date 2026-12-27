package com.example.salesmanagement.ecorder.application;

import java.util.List;

/** 配送依頼の行の集まり。 */
public record 配送依頼の一覧(List<配送依頼の行> 並び) {

    public 配送依頼の一覧 {
        並び = List.copyOf(並び);
    }
}
