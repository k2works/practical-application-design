package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 引当明細。どのロットから、いくつ引き当てたか。
 */
@ValueObject
public record 引当明細(ロット番号 ロット, int 数量) {

    public 引当明細 {
        if (数量 <= 0) {
            throw new 業務ルール違反("引当の数量は 1 以上です");
        }
    }
}
