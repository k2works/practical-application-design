package com.example.productionmanagement.master.presentation;

import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の内容;

/** 製品の一覧の 1 行。 */
public record 製品の表示(String code, String name, String category, String material, String priceRange,
        boolean stopped) {

    static 製品の表示 作る(製品 製品) {
        製品の内容 内容 = 製品.内容();
        return new 製品の表示(製品.コード().値(), 内容.名称().値(), 内容.区分().name(),
                内容.材質().値(), 内容.価格帯().値(), 製品.状態().停止中());
    }
}
