package com.example.productionmanagement.inventory.domain;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.ValueObject;

/** 製品ごとの、帳簿の数と数えた数。数えるまで実数は null。 */
@ValueObject
public record 棚卸明細(製品コード 製品, int 帳簿数, Integer 実数, String 理由) {

    private static final int 理由の長さ = 200;

    public 棚卸明細 {
        if (実数 != null && 実数 < 0) {
            throw new 業務ルール違反("実在庫数は、0 以上です");
        }
        if (理由.length() > 理由の長さ) {
            throw new 業務ルール違反("差異の理由は、" + 理由の長さ + " 文字までです");
        }
    }

    public int 差異() {
        return 実数 == null ? 0 : 実数 - 帳簿数;
    }

    /** 帳簿の数を取り直し、数える前に戻す。 */
    棚卸明細 数え直す(int 今の数) {
        return new 棚卸明細(製品, 今の数, null, "");
    }

    boolean 理由がない() {
        return 差異() != 0 && 理由.isEmpty();
    }
}
