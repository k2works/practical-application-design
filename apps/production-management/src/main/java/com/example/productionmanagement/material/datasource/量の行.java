package com.example.productionmanagement.material.datasource;

import java.math.BigDecimal;
import java.time.LocalDate;

record 量の行(String 資材コード, LocalDate 日付, BigDecimal 量) {
}
