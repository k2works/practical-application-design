package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期限の区分。在庫の期限別内訳で、残日数を区切る。境界の日は、短い方の区分に入れる（7 日目は「7 日以内」）。
 */
@ValueObject
public enum 期限の区分 {
    期限切れ("期限切れ"), 七日以内("7 日以内"), 三十日以内("30 日以内"), 九十日以内("90 日以内"), それ以降("それ以降");

    private static final int 七日 = 7;
    private static final int 三十日 = 30;
    private static final int 九十日 = 90;

    private final String ラベル;

    期限の区分(String ラベル) {
        this.ラベル = ラベル;
    }

    public String 表示名() {
        return ラベル;
    }

    /** 残日数から区分を決める。負なら期限切れ。 */
    public static 期限の区分 区分する(long 残日数) {
        if (残日数 < 0) {
            return 期限切れ;
        }
        if (残日数 <= 七日) {
            return 七日以内;
        }
        if (残日数 <= 三十日) {
            return 三十日以内;
        }
        return 残日数 <= 九十日 ? 九十日以内 : それ以降;
    }
}
