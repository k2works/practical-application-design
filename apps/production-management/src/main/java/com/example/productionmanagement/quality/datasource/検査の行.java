package com.example.productionmanagement.quality.datasource;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.production.domain.確定要求ID;
import java.time.LocalDate;

/** 工程検査データの行。 */
public record 検査の行(
        String 工程検査番号, String 作業指示番号, String 品目コード, String 工程コード, LocalDate 検査日,
        String 検査担当者コード, int 合格数, int 不合格数, String 確定要求ID) {
}
