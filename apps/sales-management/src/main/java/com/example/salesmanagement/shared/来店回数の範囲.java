package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 来店回数の範囲。取り消していない購買のある日の数で数える（同じ日の複数の販売は 1 回。IT10 Q27）。
 * 最小・最大は、どちらか一方だけでも、両方でもよい。どちらも無いのは、指定しないこと。
 */
@ValueObject
public record 来店回数の範囲(Integer 最小, Integer 最大) {

    public 来店回数の範囲 {
        if (最小 != null && 最小 < 0 || 最大 != null && 最大 < 0) {
            throw new 業務ルール違反("来店回数は 0 以上にしてください");
        }
        if (最小 != null && 最大 != null && 最小 > 最大) {
            throw new 業務ルール違反("来店回数の最小は、最大以下にしてください");
        }
    }

    public static 来店回数の範囲 of(Integer 最小, Integer 最大) {
        return new 来店回数の範囲(最小, 最大);
    }

    public static 来店回数の範囲 なし() {
        return new 来店回数の範囲(null, null);
    }

    /** 絞り込みになっているか。最小が 0 だけなら、購買のある顧客はすべて合うので、指定していないのと同じ。 */
    public boolean 指定あり() {
        return 最小 != null && 最小 > 0 || 最大 != null;
    }
}
