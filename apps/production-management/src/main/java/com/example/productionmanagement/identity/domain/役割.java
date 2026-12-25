package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 利用者の役割。兼務できる。 */
@ValueObject
public enum 役割 {
    営業,
    生産管理課,
    製造課,
    品質管理課,
    社長,
    管理者
}
