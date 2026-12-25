package com.example.accounting.shared;

import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 勘定科目コード。
 * 5 桁の数字で、先頭の 1 桁が大分類を表す。
 */
@ValueObject
public record 勘定科目コード(String 値) {

    private static final Pattern 形式 = Pattern.compile("[1-9][0-9]{4}");

    public 勘定科目コード {
        if (値 == null || !形式.matcher(値).matches()) {
            throw new 業務ルール違反("コードは、1〜9 で始まる 5 桁の数字（半角）で入力してください。");
        }
    }

    public int 大分類の番号() {
        return 値.charAt(0) - '0';
    }
}
