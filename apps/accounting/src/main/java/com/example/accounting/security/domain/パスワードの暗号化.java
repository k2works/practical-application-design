package com.example.accounting.security.domain;

import org.jmolecules.ddd.annotation.Service;

/**
 * パスワードの暗号化。
 */
@Service
@FunctionalInterface
public interface パスワードの暗号化 {

    パスワードハッシュ 暗号化する(初期パスワード パスワード);
}
