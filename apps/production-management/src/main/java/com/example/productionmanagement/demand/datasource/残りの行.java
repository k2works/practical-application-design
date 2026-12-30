package com.example.productionmanagement.demand.datasource;

import java.math.BigDecimal;
import java.time.LocalDate;

record 残りの行(String 製品コード, int 工順, String 設備コード, LocalDate 週, BigDecimal 数) {
}
