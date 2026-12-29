package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.material.domain.使用量;
import com.example.productionmanagement.material.domain.構成の行;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.shared.業務ルール違反;

/** 資材構成の行の入力。 */
record 構成の入力(String process, String material, String quantity) {

    static final 構成の入力 空 = new 構成の入力("", "", "");

    構成の行 行() {
        if (process.isEmpty()) {
            throw new 業務ルール違反("この製品の工程を選んでください");
        }
        if (material.isEmpty()) {
            throw new 業務ルール違反("資材を選んでください");
        }
        return new 構成の行(new 工程コード(process), new 資材コード(material), 使用量.読む(quantity));
    }
}
