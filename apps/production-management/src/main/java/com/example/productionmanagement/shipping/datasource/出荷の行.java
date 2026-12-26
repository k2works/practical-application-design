package com.example.productionmanagement.shipping.datasource;

import java.time.LocalDate;

/** 出荷データの行。受注明細と明細は、別に読む。 */
public record 出荷の行(
        String 出荷番号, LocalDate 出荷予定日, String 指示要求ID, String ステータス) {
}
