package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 操作が成功したか。
 */
@ValueObject
public enum 記録の結果 {
    成功,
    失敗
}
