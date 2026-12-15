package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用者の所属に選ぶ部門。
 */
@ValueObject
public record 部門(String 部門コード, String 部門名) {
}
