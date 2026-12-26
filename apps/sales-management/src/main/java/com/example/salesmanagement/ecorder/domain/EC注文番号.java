package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** EC が付けた注文番号。同じ注文番号の再受信は、取り込まない（冪等の鍵）。 */
@ValueObject
public record EC注文番号(String 値) {

    private static final int 上限 = 64;

    public EC注文番号 {
        if (値 == null || 値.isBlank()) {
            throw new 業務ルール違反("EC 注文番号がありません");
        }
        値 = 値.strip();
        if (値.length() > 上限) {
            throw new 業務ルール違反("EC 注文番号は、" + 上限 + " 文字までです");
        }
    }
}
