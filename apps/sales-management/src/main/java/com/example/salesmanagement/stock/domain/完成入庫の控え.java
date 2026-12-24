package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 記録した完成入庫の控え。完成入庫の番号と、作った製品のロット、使った原料のロット。
 */
@ValueObject
public record 完成入庫の控え(完成入庫番号 番号, ロット番号 ロット, 製造使用の明細の一覧 使った原料) {
}
