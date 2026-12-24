package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 完成品を作るために使う原料と、その数量。
 */
@ValueObject
public record 原料の使用(商品コード 原料, int 数量) {

    public 原料の使用 {
        if (原料 == null) {
            throw new 業務ルール違反("原料を選んでください");
        }
        if (数量 <= 0) {
            throw new 業務ルール違反("原料の数量は 1 以上で入力してください");
        }
    }
}
