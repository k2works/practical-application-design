package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.master.domain.工程一覧;
import com.example.productionmanagement.master.domain.標準工程;
import com.example.productionmanagement.material.domain.構成の行;
import com.example.productionmanagement.material.domain.資材;
import com.example.productionmanagement.material.domain.資材一覧;

/** 資材構成の 1 行。標準工程から外れた工程の行は、使わないことを示す。 */
record 構成の表示の行(String processCode, String process, String materialCode, String material, String quantity,
        boolean unused) {

    static 構成の表示の行 作る(構成の行 行, 資材一覧 資材, 工程一覧 工程, 標準工程 標準) {
        資材 使う資材 = 資材.選ぶ(行.資材());
        return new 構成の表示の行(行.工程().値(), 工程.名称(行.工程()), 行.資材().値(), 使う資材.内容().名称(),
                行.使用量().表示() + " " + 使う資材.内容().単位().記号(), !標準.値().contains(行.工程()));
    }
}
