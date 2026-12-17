package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 案内の本文。前後の空白は取り、途中の改行は残す。1 文字から 2000 文字まで。 */
@ValueObject
public record 案内の本文(String 値) {

    public static final int 最大の長さ = 2_000;

    public 案内の本文 {
        値 = 値 == null ? "" : 値.strip();
        if (値.isEmpty()) {
            throw new 業務ルール違反("本文を入力してください");
        }
        if (値.length() > 最大の長さ) {
            throw new 業務ルール違反("本文は " + 最大の長さ + " 文字までです");
        }
    }
}
