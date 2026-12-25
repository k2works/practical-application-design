package com.example.accounting.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 仕訳金額。
 * 明細の金額。貸借の向きは貸借区分で表すので、符号を持たない（データモデル 5.3）。
 */
@ValueObject
public record 仕訳金額(金額 値) {

    private static final 金額 最小 = 金額.円(1);
    private static final 金額 最大 = 金額.円(99_999_999_999_999L);

    public 仕訳金額 {
        if (値.引く(最小).負である() || 最大.引く(値).負である()) {
            throw new 業務ルール違反("明細の金額は、1 円以上 99,999,999,999,999 円以下で入力してください。");
        }
    }
}
