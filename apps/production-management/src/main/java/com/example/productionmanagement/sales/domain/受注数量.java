package com.example.productionmanagement.sales.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注した製品の個数。 */
@ValueObject
public record 受注数量(int 値) {

    private static final int 上限 = 999_999;

    public 受注数量 {
        if (値 < 1 || 値 > 上限) {
            throw 範囲外();
        }
    }

    /** 画面で入力された文字列から作る。 */
    public static 受注数量 読む(String 入力) {
        try {
            return new 受注数量(Integer.parseInt(入力.strip()));
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) 範囲外().initCause(例外);
        }
    }

    private static 業務ルール違反 範囲外() {
        return new 業務ルール違反("数量は、1〜999,999 の整数で入力してください");
    }
}
