package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 残数。ロットから引き当てられる数量。入出庫履歴から導く。
 */
@ValueObject
public record 残数(int 値) {

    public 残数 {
        if (値 < 0) {
            throw new 業務ルール違反("残数が負になりました");
        }
    }

    public boolean 使い切った() {
        return 値 == 0;
    }
}
