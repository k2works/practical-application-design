package com.example.productionmanagement.planning.datasource;

import com.example.productionmanagement.planning.domain.対応受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;

/** ロットと受注明細の対応の行。 */
public record 対応の行(String 作業指示番号, String 受注番号, int 受注行番号, int 対応数量) {

    受注明細番号 番号() {
        return new 受注明細番号(new 受注番号(受注番号), 受注行番号);
    }

    対応受注明細 対応() {
        return new 対応受注明細(番号(), 対応数量);
    }
}
