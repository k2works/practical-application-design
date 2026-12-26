package com.example.productionmanagement.metrics.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 進捗ボードの絞り込み。空の文字は、絞り込まない。 */
@ValueObject
public record 進捗の条件(対象週 週, String 設備コード, String 品目コード) {
}
