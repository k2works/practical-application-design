package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 登録番号。
 * 適格請求書発行事業者の登録番号。T と 13 桁の数字。
 */
@ValueObject
public record 登録番号(String 値) {

    private static final Pattern 形式 = Pattern.compile("T\\d{13}");

    public 登録番号 {
        if (値 == null || !形式.matcher(値).matches()) {
            throw new 業務ルール違反("登録番号は、T と 13 桁の数字（半角）で入力してください。");
        }
    }
}
