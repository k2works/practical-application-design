package com.example.accounting.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 監査操作。
 * 監査ログに残す操作の種類。使う操作だけを置き、ほかの種類は使うときに足す（データモデル 3.2）。
 */
@ValueObject
public enum 監査操作 {
    登録,
    変更,
    無効化,
    削除,
    権限変更,
    確定,
    訂正,
    締め申請,
    締め取り下げ,
    出力,
    ログイン成功,
    ログイン失敗,
    拒否
}
