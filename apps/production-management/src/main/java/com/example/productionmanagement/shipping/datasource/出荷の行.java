package com.example.productionmanagement.shipping.datasource;

import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shipping.domain.出荷番号;
import java.time.LocalDate;

/** 出荷データの行。1 つの出荷は、1 つの受注明細だけを持つ。 */
public record 出荷の行(
        String 出荷番号, String 受注番号, int 受注行番号, LocalDate 出荷予定日, String 指示要求ID, String ステータス) {
}
