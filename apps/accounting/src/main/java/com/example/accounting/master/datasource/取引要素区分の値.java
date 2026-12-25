package com.example.accounting.master.datasource;

import com.example.accounting.master.domain.取引要素区分;

/**
 * 取引要素区分の値。
 * 業務では「純資産」と呼び、データベースには「資本」で残す（データモデル 3.2）。
 */
final class 取引要素区分の値 {

    private static final String 純資産の値 = "資本";

    private 取引要素区分の値() {
    }

    static String データベースの値(取引要素区分 区分) {
        return 区分 == 取引要素区分.純資産 ? 純資産の値 : 区分.name();
    }

    static 取引要素区分 業務の区分(String 値) {
        return 純資産の値.equals(値) ? 取引要素区分.純資産 : 取引要素区分.valueOf(値);
    }
}
