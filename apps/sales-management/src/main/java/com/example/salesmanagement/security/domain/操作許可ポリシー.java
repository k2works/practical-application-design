package com.example.salesmanagement.security.domain;

import org.jmolecules.ddd.annotation.Service;

/**
 * 有効で初回のパスワードを設定した利用者の役割が、操作を許すときだけ認める。
 */
@Service
public class 操作許可ポリシー {

    public boolean 許すか(利用者 利用者, 操作 操作, 役割操作権限 権限) {
        return 利用者.業務を始められる() && 権限.許すか(利用者.役割(), 操作);
    }
}
