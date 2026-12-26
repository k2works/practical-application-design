package com.example.productionmanagement.metrics.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** ロットの工程の、いまの進み。 */
@ValueObject
public enum 進捗の状態 {
    未着手,
    仕掛,
    一部完了,
    完了
}
