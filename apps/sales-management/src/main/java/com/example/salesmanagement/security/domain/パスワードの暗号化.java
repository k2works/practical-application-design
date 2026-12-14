package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.Service;

/**
 * パスワードの暗号化。
 */
@FunctionalInterface
@Service
public interface パスワードの暗号化 {

    パスワードハッシュ 暗号化する(初期パスワード パスワード);
}
