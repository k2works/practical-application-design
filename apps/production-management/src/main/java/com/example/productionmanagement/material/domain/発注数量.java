package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.math.BigDecimal;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 発注する資材の量。単位は資材の単位。 */
@ValueObject
public record 発注数量(BigDecimal 値) {

    private static final Pattern 数の形 = Pattern.compile("\\d{1,7}(\\.\\d{1,4})?");

    public 発注数量 {
        値 = 値.stripTrailingZeros();
        if (値.signum() <= 0 || !数の形.matcher(値.toPlainString()).matches()) {
            throw 読めない();
        }
    }

    public static 発注数量 読む(String 入力) {
        String 値 = 入力.strip();
        if (!数の形.matcher(値).matches()) {
            throw 読めない();
        }
        return new 発注数量(new BigDecimal(値));
    }

    private static 業務ルール違反 読めない() {
        return new 業務ルール違反("発注数量は、0 より大きい数を小数 4 桁までで入力してください");
    }

    public String 表示() {
        return 値.toPlainString();
    }
}
