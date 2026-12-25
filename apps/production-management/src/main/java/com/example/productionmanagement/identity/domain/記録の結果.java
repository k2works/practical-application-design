package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 操作が成功したか、失敗したか。 */
@ValueObject
public enum 記録の結果 {
    成功,
    失敗
}
