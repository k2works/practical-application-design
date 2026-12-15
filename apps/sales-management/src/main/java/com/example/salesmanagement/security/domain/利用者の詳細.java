package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 利用者の管理の画面で見る内容。
 */
@ValueObject
public record 利用者の詳細(利用者の内容 内容, String 部門名, 利用者状態 状態) {

    public boolean 停止中() {
        return 状態 == 利用者状態.停止;
    }
}
