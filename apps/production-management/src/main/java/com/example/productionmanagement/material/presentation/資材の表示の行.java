package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.domain.資材;

/** 資材の一覧の 1 行。 */
record 資材の表示の行(String code, String name, String kind, String unit, int leadDays, String supplier) {

    static 資材の表示の行 作る(資材 資材) {
        return new 資材の表示の行(資材.コード().値(), 資材.内容().名称(), 資材.内容().区分().name(),
                資材.内容().単位().記号(), 資材.内容().調達().調達日数(), 資材.内容().調達().仕入先名());
    }
}
