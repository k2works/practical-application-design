package com.example.salesmanagement.shared;

import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 円単位の金額。
 */
@ValueObject
public record 金額(long 円) {

    public static final 金額 零 = new 金額(0);

    public 金額 足す(金額 他) {
        return new 金額(Math.addExact(円, 他.円));
    }

    public 金額 引く(金額 他) {
        return new 金額(Math.subtractExact(円, 他.円));
    }

    public 金額 掛ける(long 個数) {
        return new 金額(Math.multiplyExact(円, 個数));
    }

    /** 税率などの割合を掛けた金額。円未満は丸め方に従う。 */
    public 金額 割合分(BigDecimal 割合, 円未満の丸め方 丸め方) {
        return new 金額(BigDecimal.valueOf(円).multiply(割合).setScale(0, 丸め方.方式()).longValueExact());
    }
}
