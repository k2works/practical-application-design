package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 製品コード。
 * 利用者が決める、半角の英大文字・数字・ハイフン 10 文字までの番号。
 */
@ValueObject
public record 製品コード(String 値) {

    private static final Pattern 形式 = Pattern.compile("[A-Z0-9-]{1,10}");

    public 製品コード {
        if (値 == null || !形式.matcher(値).matches()) {
            throw new 業務ルール違反("コードは、半角の英大文字・数字・ハイフンで 10 文字までで入力してください。");
        }
    }
}
