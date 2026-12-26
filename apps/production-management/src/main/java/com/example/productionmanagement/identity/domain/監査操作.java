package com.example.productionmanagement.identity.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/** 監査ログに残す操作。ほかの業務の操作は、記録を始めるときに足す。 */
@ValueObject
public enum 監査操作 {
    ログイン成功,
    ログイン失敗,
    拒否,
    登録,
    更新,
    確定,
    訂正,
    取消,
    権限変更
}
