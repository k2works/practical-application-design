package com.example.accounting.master.domain;

import com.example.accounting.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 勘定科目名。
 */
@ValueObject
public record 勘定科目名(String 値) {

    private static final int 最大の長さ = 100;
    private static final int 略名の長さ = 50;

    public 勘定科目名 {
        値 = 値 == null ? "" : 値.strip();
        if (値.isEmpty()) {
            throw new 業務ルール違反("名称を入力してください。");
        }
        if (値.length() > 最大の長さ) {
            throw new 業務ルール違反("名称は 100 文字以内で入力してください。");
        }
    }

    public String 略名() {
        return 値.substring(0, Math.min(値.length(), 略名の長さ));
    }
}
