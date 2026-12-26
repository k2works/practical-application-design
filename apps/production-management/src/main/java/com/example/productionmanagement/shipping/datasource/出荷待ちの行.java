package com.example.productionmanagement.shipping.datasource;

import com.example.productionmanagement.sales.domain.受注番号;
import java.time.LocalDate;

/** 出荷の指示を待っている受注明細の行。 */
public record 出荷待ちの行(
        String 受注番号, int 受注行番号, String 品目コード, int 受注数量, LocalDate 納期, String 取引先コード,
        int 納品先番号, String 取引先名, String 納品先名,
        Integer 納品リードタイム日数) {
}
