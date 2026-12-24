package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import java.util.UUID;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 再送防止の識別子（ADR-020）。画面を開くたびに作り、確定の POST に持たせる。
 * 同じ識別子の 2 回目の確定は、新しく作らず、1 回目の結果を返す。値が無い（なし）ときは、再送を防がない。
 */
@ValueObject
public record 再送防止の識別子(String 値) {

    private static final int 最大の長さ = 36;
    private static final Pattern 使える文字 = Pattern.compile("[A-Za-z0-9-]+");

    public 再送防止の識別子 {
        if (値 != null && (値.length() > 最大の長さ || !使える文字.matcher(値).matches())) {
            throw new 業務ルール違反("再送防止の識別子が正しくありません。画面を開き直してください");
        }
    }

    public static 再送防止の識別子 なし() {
        return new 再送防止の識別子(null);
    }

    public static 再送防止の識別子 新しく作る() {
        return new 再送防止の識別子(UUID.randomUUID().toString());
    }

    /** 画面から届いた値。空や空白は「なし」。前後の空白は除く。 */
    public static 再送防止の識別子 画面の値(String 画面の値) {
        return 画面の値 == null || 画面の値.isBlank() ? なし() : new 再送防止の識別子(画面の値.strip());
    }

    public boolean ある() {
        return 値 != null;
    }
}
