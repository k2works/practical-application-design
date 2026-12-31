package com.example.accounting.closing.presentation;

/** 締めの申請の画面の入力。チェックがなければ項目が送られず、承知していない。 */
record 締めの申請の入力(Boolean withoutOpeningBalance) {

    boolean 承知した() {
        return Boolean.TRUE.equals(withoutOpeningBalance);
    }
}
