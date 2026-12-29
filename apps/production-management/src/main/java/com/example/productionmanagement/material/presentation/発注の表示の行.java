package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.domain.資材;
import com.example.productionmanagement.material.domain.資材一覧;
import com.example.productionmanagement.material.domain.資材発注;

/** 発注の一覧と発注書の 1 件。 */
record 発注の表示の行(String number, 資材の表示の行 material, String quantity, String supplier, String orderedOn,
        String due, 進み progress, int version) {

    record 進み(String status, String received, boolean cancelable, boolean receivable) {
    }

    static 発注の表示の行 作る(資材発注 発注, 資材一覧 資材) {
        資材 頼んだ資材 = 資材.選ぶ(発注.内容().資材());
        return new 発注の表示の行(発注.番号().値(), 資材の表示の行.作る(頼んだ資材), 発注.内容().数量().表示(),
                発注.内容().仕入先名(), 発注.内容().期日().発注日().toString(), 発注.内容().期日().納期().toString(),
                new 進み(発注.進み().状態().name(), 発注.進み().入荷済().stripTrailingZeros().toPlainString(),
                        発注.進み().状態().取り消せる(), 発注.進み().状態().入荷を待つ()),
                発注.版());
    }
}
