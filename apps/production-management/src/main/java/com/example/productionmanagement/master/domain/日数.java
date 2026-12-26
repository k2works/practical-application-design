package com.example.productionmanagement.master.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 納期や納品までの、暦日の数。 */
@ValueObject
public record 日数(int 値) {

    private static final int 上限 = 99;

    /** 画面で入力された文字列から作る。項目名は、断るときの文に使う。 */
    public static 日数 読む(String 項目名, String 入力) {
        try {
            int 読んだ値 = Integer.parseInt(入力.strip());
            if (読んだ値 >= 0 && 読んだ値 <= 上限) {
                return new 日数(読んだ値);
            }
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) 範囲外(項目名).initCause(例外);
        }
        throw 範囲外(項目名);
    }

    private static 業務ルール違反 範囲外(String 項目名) {
        return new 業務ルール違反(項目名 + "は、0〜99 の整数で入力してください");
    }
}
