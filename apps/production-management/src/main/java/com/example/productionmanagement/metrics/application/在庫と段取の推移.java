package com.example.productionmanagement.metrics.application;

import com.example.productionmanagement.metrics.domain.推移の月;
import com.example.productionmanagement.metrics.domain.推移の表;

/** 在庫と段取時間の、月ごとの推移。 */
public record 在庫と段取の推移(推移の月 月, 推移の表 在庫, 推移の表 段取) {
}
