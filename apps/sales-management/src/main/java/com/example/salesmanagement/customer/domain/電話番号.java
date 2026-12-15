package com.example.salesmanagement.customer.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 電話番号。ハイフンと空白を取り除いた、10 桁か 11 桁の数字で持つ。 */
@ValueObject
public record 電話番号(String 値) {

    private static final Pattern 桁 = Pattern.compile("\\d{10,11}");

    public 電話番号 {
        String 数字 = 値 == null ? "" : 値.replaceAll("[\\s-]", "");
        if (!桁.matcher(数字).matches()) {
            throw new 業務ルール違反("電話番号は 10 桁か 11 桁の数字で入力してください（ハイフンは入れても構いません）");
        }
        値 = 数字;
    }
}
