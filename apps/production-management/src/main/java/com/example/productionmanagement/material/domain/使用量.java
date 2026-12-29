package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import java.math.BigDecimal;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品 1 個を作るのに使う資材の量。単位は資材の単位。 */
@ValueObject
public record 使用量(BigDecimal 値) {

    private static final Pattern 数の形 = Pattern.compile("\\d{1,5}(\\.\\d{1,4})?");

    public 使用量 {
        値 = 値.stripTrailingZeros();
        if (値.signum() <= 0 || !数の形.matcher(値.toPlainString()).matches()) {
            throw 読めない();
        }
    }

    public static 使用量 読む(String 入力) {
        String 値 = 入力.strip();
        if (!数の形.matcher(値).matches()) {
            throw 読めない();
        }
        return new 使用量(new BigDecimal(値));
    }

    private static 業務ルール違反 読めない() {
        return new 業務ルール違反("使用量は、0 より大きい数を小数 4 桁までで入力してください");
    }

    public String 表示() {
        return 値.toPlainString();
    }
}
