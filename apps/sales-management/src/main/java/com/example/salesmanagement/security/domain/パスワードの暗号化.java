package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.Service;

/**
 * パスワードの暗号化。
 */
@Service
public interface パスワードの暗号化 {

    パスワードハッシュ 暗号化する(パスワード パスワード);

    boolean 一致する(パスワード パスワード, パスワードハッシュ ハッシュ);
}
