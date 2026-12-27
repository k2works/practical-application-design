package com.example.productionmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 監視が数える出来事（運用要件 4.2）。構造化ログでは event の値になる。 */
@ValueObject
public enum 監視の出来事 {
    LOGIN_FAILURE,
    ACCOUNT_LOCKED,
    ACCESS_DENIED,
    IMPORT_FAILURE,
    AUDIT_FAILURE,
    STOCK_INCONSISTENT,
    STOCK_SHORT,
    IMPORT_MISSING,
    PLAN_UNCONFIRMED
}
