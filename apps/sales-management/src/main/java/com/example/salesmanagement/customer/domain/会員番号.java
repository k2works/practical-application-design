package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 会員番号。前後の空白を除き、20 文字以内。 */
@ValueObject
public record 会員番号(String 値) {

    private static final int 最大の文字数 = 20;

    public 会員番号 {
        if (値 == null || 値.isBlank() || 値.strip().length() > 最大の文字数) {
            throw new 業務ルール違反("会員番号は 20 文字以内で入力してください");
        }
        値 = 値.strip();
    }
}
