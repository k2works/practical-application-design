package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 税区分コード。
 * 課税取引マスタの 2 桁の番号。
 */
@ValueObject
public record 税区分コード(String 値) {

    private static final Pattern 形式 = Pattern.compile("[0-9]{2}");

    public 税区分コード {
        if (値 == null || !形式.matcher(値).matches()) {
            throw new 業務ルール違反("税区分を選んでください。");
        }
    }
}
