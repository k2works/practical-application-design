package com.example.productionmanagement.quality.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 検査で合格した数と、不合格だった数。 */
@ValueObject
public record 検査数(int 合格, int 不合格) {

    private static final int 上限 = 999_999;

    public 検査数 {
        範囲を確かめる("合格数", 合格);
        範囲を確かめる("不合格数", 不合格);
    }

    /** 画面で入力された文字列から作る。不合格数を空にすると、0 とみなす。 */
    public static 検査数 読む(String 合格, String 不合格) {
        return new 検査数(数にする("合格数", 合格), 不合格.isBlank() ? 0 : 数にする("不合格数", 不合格));
    }

    public int 合計() {
        return 合格 + 不合格;
    }

    private static int 数にする(String 項目名, String 入力) {
        try {
            return Integer.parseInt(入力.strip());
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) 範囲外(項目名).initCause(例外);
        }
    }

    private static void 範囲を確かめる(String 項目名, int 数) {
        if (数 < 0 || 数 > 上限) {
            throw 範囲外(項目名);
        }
    }

    private static 業務ルール違反 範囲外(String 項目名) {
        return new 業務ルール違反(項目名 + "は、0〜999,999 の整数で入力してください");
    }
}
