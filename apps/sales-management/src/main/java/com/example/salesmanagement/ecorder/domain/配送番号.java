package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 配送業者が付けた配送番号。空でなく、30 文字以内。前後の空白は除く。 */
@ValueObject
public record 配送番号(String 値) {

    private static final int 最大の長さ = 30;

    public 配送番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("配送番号を入力してください");
        }
        値 = 値.strip();
        if (値.length() > 最大の長さ) {
            throw new 業務ルール違反("配送番号は 30 文字以内で入力してください");
        }
    }
}
