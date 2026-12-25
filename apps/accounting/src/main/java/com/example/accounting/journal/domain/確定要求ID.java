package com.example.accounting.journal.domain;

import com.example.accounting.shared.業務ルール違反;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 確定要求 ID。
 * 確定のたびに端末が付ける。再送しても、確定を 1 回だけにする。
 */
@ValueObject
public record 確定要求ID(String 値) {

    private static final Pattern 形式 = Pattern.compile("[0-9A-Za-z-]{1,36}");

    public 確定要求ID {
        if (値 == null || !形式.matcher(値).matches()) {
            throw new 業務ルール違反("確定要求 ID は、半角の英数字とハイフンの 36 文字以内にしてください。");
        }
    }
}
