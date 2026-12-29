package com.example.productionmanagement.material.presentation;

import com.example.productionmanagement.material.domain.資材の数え直し;
import com.example.productionmanagement.material.domain.資材コード;
import java.math.BigDecimal;

/** 資材の棚卸の入力。 */
record 数え直しの入力(String book, String counted, String reason, String requestId) {

    資材の数え直し 数え直し(String 資材) {
        return new 資材の数え直し(new 資材コード(資材), new BigDecimal(book), 資材の数え直し.実数を読む(counted), reason);
    }
}
