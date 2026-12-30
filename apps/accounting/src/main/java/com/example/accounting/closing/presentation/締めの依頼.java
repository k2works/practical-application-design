package com.example.accounting.closing.presentation;

import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;

/** 画面から頼む締めの操作と、できたときの知らせ。 */
record 締めの依頼(締めの実行 実行, String 知らせ) {

    @FunctionalInterface
    interface 締めの実行 {
        void 実行する(会計期間ID 番号, 操作者 操作者);
    }
}
