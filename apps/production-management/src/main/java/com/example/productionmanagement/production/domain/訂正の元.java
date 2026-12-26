package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 訂正する実績と、その理由。 */
@ValueObject
public record 訂正の元(実績番号 番号, String 理由) {

    private static final int 理由の上限 = 200;

    public 訂正の元 {
        理由 = 理由.strip();
        if (理由.isEmpty() || 理由.length() > 理由の上限) {
            throw new 業務ルール違反("訂正の理由を、200 文字までで入力してください");
        }
    }
}
