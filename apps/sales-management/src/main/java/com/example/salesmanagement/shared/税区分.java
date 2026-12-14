package com.example.salesmanagement.shared;

import java.math.BigDecimal;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 税区分。単価に税を含むかを表す。
 */
@ValueObject
public enum 税区分 {
    外税,
    内税,
    非課税;

    /** 単価に個数を掛けた金額から、消費税額を求める。端数は丸め方に従う。 */
    public 金額 消費税(金額 本体, BigDecimal 税率, 円未満の丸め方 丸め方) {
        return switch (this) {
            case 外税 -> 本体.割合分(税率, 丸め方);
            case 内税 -> new 金額(BigDecimal.valueOf(本体.円())
                    .multiply(税率)
                    .divide(BigDecimal.ONE.add(税率), 0, 丸め方.方式())
                    .longValueExact());
            case 非課税 -> 金額.零;
        };
    }

    /** 支払う額。外税だけが、金額に税を足す。 */
    public 金額 税込(金額 本体, 金額 消費税額) {
        return this == 外税 ? 本体.足す(消費税額) : 本体;
    }
}
