package com.example.salesmanagement.stock.application;

import java.util.List;

/**
 * 引当の見込みの並び。単品は 1 つ、ギフトセットは構成商品ごと。
 */
public record 見込みの一覧(List<引当の見込み> 見込み) {

    public 見込みの一覧 {
        見込み = List.copyOf(見込み);
    }

    public boolean 確定できる() {
        return 見込み.stream().allMatch(引当の見込み::確定できる);
    }
}
