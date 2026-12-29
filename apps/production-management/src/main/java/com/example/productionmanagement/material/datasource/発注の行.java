package com.example.productionmanagement.material.datasource;

import java.math.BigDecimal;
import java.time.LocalDate;

record 発注の行(String 発注番号, String 資材コード, String 仕入先名, BigDecimal 発注数量, LocalDate 発注日, LocalDate 納期,
        String 状態, int 版,
        BigDecimal 入荷済) {
}
