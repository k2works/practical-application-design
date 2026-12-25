package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者が有効か、停止されているか。 */
@ValueObject
public enum 利用者状態 {
    有効,
    停止
}
