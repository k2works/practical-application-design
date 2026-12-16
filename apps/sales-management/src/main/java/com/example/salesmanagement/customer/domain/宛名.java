package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** ギフト送付先の宛名。空にできず、100 文字以内。 */
@ValueObject
public record 宛名(String 値) {

    private static final int 最大の文字数 = 100;

    public 宛名 {
        if (値 == null || 値.isBlank() || 値.strip().length() > 最大の文字数) {
            throw new 業務ルール違反("宛名を 100 文字以内で入力してください");
        }
        値 = 値.strip();
    }
}
