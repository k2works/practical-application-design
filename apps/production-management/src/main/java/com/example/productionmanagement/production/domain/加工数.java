package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 工程で完了した良品の個数。 */
@ValueObject
public record 加工数(int 値) {

    private static final int 上限 = 999_999;

    public 加工数 {
        if (値 < 0 || 値 > 上限) {
            throw 範囲外();
        }
    }

    /** 画面で入力された文字列から作る。 */
    public static 加工数 読む(String 入力) {
        try {
            return new 加工数(Integer.parseInt(入力.strip()));
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) 範囲外().initCause(例外);
        }
    }

    private static 業務ルール違反 範囲外() {
        return new 業務ルール違反("加工数は、0〜999,999 の整数で入力してください");
    }
}
