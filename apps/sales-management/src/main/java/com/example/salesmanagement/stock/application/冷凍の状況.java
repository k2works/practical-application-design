package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.stock.domain.冷凍在庫の推移;
import com.example.salesmanagement.stock.domain.期限別の内訳;

/**
 * 冷凍在庫の状況。直近の週次推移と、期限別の内訳。絞り込みとは独立に、冷凍在庫の全体を表す。
 */
public record 冷凍の状況(冷凍在庫の推移 推移, 期限別の内訳 内訳) {
}
