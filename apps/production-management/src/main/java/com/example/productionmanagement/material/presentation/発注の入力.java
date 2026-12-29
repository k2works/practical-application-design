package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.application.発注の依頼;
import com.example.productionmanagement.material.domain.発注数量;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.shared.入力の文字列;
import com.example.productionmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.Optional;

/** 発注の入力。納期は、空なら調達日数から決める。 */
record 発注の入力(String material, String quantity, String due, String requestId) {

    発注の依頼 依頼() {
        if (material.isEmpty()) {
            throw new 業務ルール違反("資材を選んでください");
        }
        Optional<LocalDate> 納期 = due.isEmpty() ? Optional.empty()
                : Optional.of(new 入力の文字列("納期", due).日付());
        return new 発注の依頼(new 資材コード(material), 発注数量.読む(quantity), 納期);
    }
}
