package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 帳簿の行。ロットごとの、期限と、今の残数（履歴から導いたもの）。
 */
@ValueObject
public record 帳簿の行(ロットの鍵 ロット, 期限 期限, int 残数) {

    public 帳簿の行 {
        if (残数 < 0) {
            throw new 業務ルール違反("帳簿の残数が負になりました");
        }
    }
}
