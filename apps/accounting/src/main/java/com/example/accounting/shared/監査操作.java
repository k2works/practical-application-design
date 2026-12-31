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
    取込,
    取込取消,
    締め申請,
    締め取り下げ,
    締め承認,
    締め差し戻し,
    出力,
    照会,
    ログイン成功,
    ログイン失敗,
    拒否
}
