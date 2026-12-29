package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.domain.資材;
import java.math.BigDecimal;

/** 資材在庫の一覧の 1 行。 */
record 資材在庫の表示の行(資材の表示の行 material, String stock, boolean negative, String requestId) {

    static 資材在庫の表示の行 作る(資材 資材, BigDecimal 在庫, String 要求) {
        return new 資材在庫の表示の行(資材の表示の行.作る(資材), 在庫.stripTrailingZeros().toPlainString(),
                在庫.signum() < 0, 要求);
    }
}
