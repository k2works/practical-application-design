package com.example.accounting.security.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * パスワード。
 */
@ValueObject
public sealed interface パスワード permits 初期パスワード, 本人のパスワード {

    String 値();
}
