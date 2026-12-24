package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.stock.domain.引当の計画;
import com.example.salesmanagement.stock.domain.引当候補の一覧;

/**
 * 引当の見込み。確定する前に、候補と割り当てと不足数量を見せる（書き込まない）。
 */
public record 引当の見込み(String 商品名, 引当候補の一覧 候補, 引当の計画 計画) {

    public boolean 確定できる() {
        return 計画.確定できる();
    }

    public int 不足数量() {
        return 計画.不足数量();
    }
}
