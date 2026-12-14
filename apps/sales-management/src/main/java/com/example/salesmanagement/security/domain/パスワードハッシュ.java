package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * パスワードハッシュ。
 */
@ValueObject
public record パスワードハッシュ(String 値) {
}
