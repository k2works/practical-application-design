package com.example.accounting.security.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * パスワードハッシュ。
 */
@ValueObject
public record パスワードハッシュ(String 値) {
}
