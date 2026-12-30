package com.example.productionmanagement.diemaking.datasource;

import com.example.productionmanagement.master.domain.担当者コード;
import java.time.LocalDate;

record 日程の行(String 案件番号, String 工程, LocalDate 予定日, String 担当者コード, LocalDate 実績日) {
}
