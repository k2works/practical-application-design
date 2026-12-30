package com.example.accounting.period.domain;

import com.example.accounting.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 差し戻しの理由。
 * 経理担当者が何を直せばよいか分かるように、差し戻すときは必ず残す。
 */
@ValueObject
public record 差し戻しの理由(String 値) {

    private static final int 最大の長さ = 200;

    public 差し戻しの理由 {
        値 = 値.strip();
        if (値.isEmpty()) {
            throw new 業務ルール違反("差し戻しの理由を入力してください。");
        }
        if (値.length() > 最大の長さ) {
            throw new 業務ルール違反("差し戻しの理由は %d 字までにしてください。".formatted(最大の長さ));
        }
    }
}
