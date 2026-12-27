package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/** 統合を解除した理由。200 文字まで。個人情報を書かない前提なので、監査の備考には出さない。 */
@ValueObject
public record 解除の理由(String 値) {

    public static final int 上限 = 200;

    public 解除の理由 {
        値 = 値 == null ? "" : 値.strip();
        if (値.isEmpty()) {
            throw new 業務ルール違反("理由がありません");
        }
        if (値.length() > 上限) {
            throw new 業務ルール違反("理由は、" + 上限 + " 文字までです");
        }
    }

    /** 画面の入力から。空なら、理由なし。 */
    public static Optional<解除の理由> 入力から(String 入力) {
        return 入力 == null || 入力.isBlank() ? Optional.empty() : Optional.of(new 解除の理由(入力));
    }
}
