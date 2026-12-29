package com.example.productionmanagement.material.domain;

import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import java.math.BigDecimal;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** 資材の実在庫を数えた結果。帳簿数は、画面に出していた数。 */
@ValueObject
public record 資材の数え直し(資材コード 資材, BigDecimal 帳簿数, BigDecimal 実数, String 理由) {

    private static final Pattern 数の形 = Pattern.compile("\\d{1,7}(\\.\\d{1,4})?");

    private static final Pattern 帳簿の形 = Pattern.compile("-?\\d{1,11}(\\.\\d{1,4})?");

    public 資材の数え直し {
        理由 = new 入力の文字列("理由", 理由).以内(200).値();
        if (帳簿数.compareTo(実数) != 0 && 理由.isEmpty()) {
            throw new 業務ルール違反("差があるときは、理由を入力してください");
        }
    }

    public static BigDecimal 帳簿数を読む(String 入力) {
        if (!帳簿の形.matcher(入力).matches()) {
            throw new 業務ルール違反("資材の在庫の画面を開き直してください");
        }
        return new BigDecimal(入力);
    }

    public static BigDecimal 実数を読む(String 入力) {
        String 値 = 入力.strip();
        if (!数の形.matcher(値).matches()) {
            throw new 業務ルール違反("実在庫は、0 以上の数を小数 4 桁までで入力してください");
        }
        return new BigDecimal(値);
    }

    public boolean 差がある() {
        return 帳簿数.compareTo(実数) != 0;
    }
}
