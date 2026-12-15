package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査ログに残す操作の区分。認可の単位（security の操作）とは別のもの。
 */
@ValueObject
public enum 監査操作 {
    閲覧,
    登録,
    更新,
    取消,
    価格変更,
    権限変更,
    ログイン成功,
    ログイン失敗,
    拒否
}
