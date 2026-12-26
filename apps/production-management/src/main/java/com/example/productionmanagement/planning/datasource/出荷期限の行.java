package com.example.productionmanagement.planning.datasource;

import com.example.productionmanagement.planning.domain.出荷期限;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import java.time.LocalDate;

/** 受注明細の納期と、納品先に届くまでの日数の行。 */
public record 出荷期限の行(String 受注番号, int 受注行番号, LocalDate 納期, Integer 納品リードタイム日数) {

    出荷期限 期限() {
        return 出荷期限.逆算する(new 受注明細番号(new 受注番号(受注番号), 受注行番号), 納期, 納品リードタイム日数);
    }
}
