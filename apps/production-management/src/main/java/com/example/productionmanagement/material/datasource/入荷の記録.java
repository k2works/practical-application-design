package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.発注番号;
import java.math.BigDecimal;
import java.time.LocalDateTime;

record 入荷の記録(発注番号 番号, BigDecimal 数量, LocalDateTime 日時, String 操作者) {
}
