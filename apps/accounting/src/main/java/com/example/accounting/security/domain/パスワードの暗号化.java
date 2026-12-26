package com.example.accounting.security.domain;

import org.jmolecules.ddd.annotation.Service;

/**
 * パスワードの暗号化。
 */
@Service
public interface パスワードの暗号化 {

    パスワードハッシュ 暗号化する(パスワード パスワード);

    boolean 一致する(String 値, パスワードハッシュ ハッシュ);
}
