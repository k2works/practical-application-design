package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * マスタの名称。
 */
@ValueObject
public record マスタ名(String 値) {

    private static final int 最大の長さ = 100;

    public マスタ名 {
        値 = 値 == null ? "" : 値.strip();
        if (値.isEmpty()) {
            throw new 業務ルール違反("名称を入力してください。");
        }
        if (値.length() > 最大の長さ) {
            throw new 業務ルール違反("名称は 100 文字以内で入力してください。");
        }
    }
}
