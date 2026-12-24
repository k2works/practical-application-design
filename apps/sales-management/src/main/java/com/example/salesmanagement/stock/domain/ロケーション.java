package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ロケーション。画面で選ぶための、保管場所と表示名（倉庫名と保管場所の区分）。
 */
@ValueObject
public record ロケーション(保管場所 場所, String 表示名) {
}
