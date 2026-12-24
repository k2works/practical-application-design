package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 製造で使った原料のロットと数量。先入先出の計画から決まる。
 */
@ValueObject
public record 製造使用の明細(商品コード 原料, ロット番号 ロット, int 数量) {

    public 製造使用の明細 {
        if (数量 <= 0) {
            throw new 業務ルール違反("使用する数量は 1 以上です");
        }
    }
}
