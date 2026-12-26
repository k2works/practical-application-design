package com.example.productionmanagement.production.domain;

import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 段取にかかった分。 */
@ValueObject
public record 段取時間(int 分) {

    private static final int 上限 = 1_440;

    public 段取時間 {
        if (分 < 0 || 分 > 上限) {
            throw 範囲外();
        }
    }

    /** 画面で入力された文字列から作る。 */
    public static 段取時間 読む(String 入力) {
        try {
            return new 段取時間(Integer.parseInt(入力.strip()));
        } catch (NumberFormatException 例外) {
            throw (業務ルール違反) 範囲外().initCause(例外);
        }
    }

    private static 業務ルール違反 範囲外() {
        return new 業務ルール違反("段取時間は、0〜1,440 分の整数で入力してください");
    }
}
