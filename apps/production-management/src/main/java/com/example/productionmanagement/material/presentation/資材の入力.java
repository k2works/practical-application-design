package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.domain.単位;
import com.example.productionmanagement.material.domain.調達条件;
import com.example.productionmanagement.material.domain.資材の内容;
import com.example.productionmanagement.material.domain.資材区分;
import com.example.productionmanagement.shared.業務ルール違反;

/** 資材の登録の入力。 */
record 資材の入力(String name, String kind, String unit, String leadDays, String supplier) {

    static final 資材の入力 空 = new 資材の入力("", "", "", "", "");

    資材の内容 内容() {
        return new 資材の内容(name, 資材区分.選ぶ(kind), 単位.選ぶ(unit), new 調達条件(日数(), supplier));
    }

    private int 日数() {
        if (!leadDays.strip().matches("\\d{1,3}")) {
            throw new 業務ルール違反("調達日数は 0 から 365 までで入力してください");
        }
        return Integer.parseInt(leadDays.strip());
    }
}
