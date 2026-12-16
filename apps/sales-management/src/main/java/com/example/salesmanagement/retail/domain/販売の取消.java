package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.Optional;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 取消の内容。理由は必須で、その他は備考が必須。備考（補足）は理由の補足で、個人情報は書かない前提で、監査ログには出さない。
 */
@ValueObject
public record 販売の取消(取消の理由 理由, String 補足) {

    private static final int 備考の長さ = 200;

    public 販売の取消 {
        if (理由 == null) {
            throw new 業務ルール違反("取消の理由を選んでください");
        }
        補足 = 補足 == null ? "" : 補足.strip();
        if (理由 == 取消の理由.その他 && 補足.isEmpty()) {
            throw new 業務ルール違反("理由がその他のときは、備考を入力してください");
        }
        if (補足.length() > 備考の長さ) {
            throw new 業務ルール違反("備考は " + 備考の長さ + " 文字までです");
        }
    }

    public Optional<String> 備考() {
        return 補足.isEmpty() ? Optional.empty() : Optional.of(補足);
    }
}
