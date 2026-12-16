package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** ギフト送付先の住所。空にできず、200 文字以内。 */
@ValueObject
public record 住所(String 値) {

    private static final int 最大の文字数 = 200;

    public 住所 {
        if (値 == null || 値.isBlank() || 値.strip().length() > 最大の文字数) {
            throw new 業務ルール違反("住所を 200 文字以内で入力してください");
        }
        値 = 値.strip();
    }
}
