package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 摘要。
 * 取引の内容。
 */
@ValueObject
public record 摘要(String 値) {

    private static final int 最大の長さ = 200;

    public 摘要 {
        値 = 値 == null ? "" : 値.strip();
        if (値.isEmpty()) {
            throw new 業務ルール違反("摘要を入力してください。");
        }
        if (値.length() > 最大の長さ) {
            throw new 業務ルール違反("摘要は 200 文字以内で入力してください。");
        }
    }
}
