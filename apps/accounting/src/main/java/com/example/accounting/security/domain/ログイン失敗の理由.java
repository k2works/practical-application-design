package com.example.accounting.security.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ログイン失敗の理由。
 * 監査ログにだけ残す。画面には出さない。
 */
@ValueObject
public enum ログイン失敗の理由 {
    停止中,
    パスワード未設定,
    ロック中,
    パスワードの誤り
}
