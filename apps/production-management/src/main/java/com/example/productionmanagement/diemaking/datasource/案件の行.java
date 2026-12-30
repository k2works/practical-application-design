package com.example.productionmanagement.diemaking.datasource;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.金型コード;
import java.time.LocalDate;

record 案件の行(String 案件番号, String 取引先コード, String 製品名, String デザイン図, LocalDate 受領日, LocalDate 希望納期,
        String 状態, LocalDate 品質確認日, String 金型コード, String 製品コード, int 版) {
}
