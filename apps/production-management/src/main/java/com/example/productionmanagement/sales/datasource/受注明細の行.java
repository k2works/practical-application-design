package com.example.productionmanagement.sales.datasource;

import com.example.productionmanagement.sales.domain.受注数量;
import com.example.productionmanagement.sales.domain.受注番号;
import java.time.LocalDate;

/** 受注明細データの行。 */
public record 受注明細の行(
        String 受注番号, int 受注行番号, String 品目コード, int 受注数量, LocalDate 納期, int 納品先番号, String ステータス, int 出荷済数) {
}
