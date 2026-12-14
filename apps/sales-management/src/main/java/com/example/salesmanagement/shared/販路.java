package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 販路。Phase 1 で動くのは直営小売だけ。
 */
@ValueObject
public enum 販路 {
    直営小売,
    EC,
    卸売
}
