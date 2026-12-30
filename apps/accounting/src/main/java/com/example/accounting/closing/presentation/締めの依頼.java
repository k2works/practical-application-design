package com.example.accounting.closing.presentation;

import com.example.accounting.closing.application.締めの申請;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;

/** 画面から頼む締めの操作と、できたときの知らせ。 */
enum 締めの依頼 {
    申請("締めを申請しました。") {
        @Override
        void 実行する(締めの申請 窓口, 会計期間ID 番号, 操作者 操作者) {
            窓口.申請する(番号, 操作者);
        }
    },
    取り下げ("締めの申請を取り下げました。") {
        @Override
        void 実行する(締めの申請 窓口, 会計期間ID 番号, 操作者 操作者) {
            窓口.取り下げる(番号, 操作者);
        }
    };

    private final String 知らせ;

    締めの依頼(String 知らせ) {
        this.知らせ = 知らせ;
    }

    abstract void 実行する(締めの申請 窓口, 会計期間ID 番号, 操作者 操作者);

    String 結果の知らせ() {
        return 知らせ;
    }
}
