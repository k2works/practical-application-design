package com.example.productionmanagement.quality.presentation;

import com.example.productionmanagement.master.domain.製品一覧;
import com.example.productionmanagement.quality.domain.検査待ち;

/** 検査を待っているロット。 */
public record 検査待ちの表示(String lot, String product, int quantity) {

    static 検査待ちの表示 作る(検査待ち 待ち, 製品一覧 製品) {
        return new 検査待ちの表示(待ち.ロット().値(), 製品.選ぶ(待ち.製品()).内容().名称().値(), 待ち.数量());
    }
}
