package com.example.productionmanagement.diemaking.presentation;

import com.example.productionmanagement.diemaking.domain.案件の内容;
import com.example.productionmanagement.diemaking.domain.案件の納期;
import com.example.productionmanagement.master.domain.顧客コード;

/** 案件を受け付ける画面の入力。 */
record 受付の入力(String customer, String product, String drawing, String received, String due) {

    案件の内容 内容() {
        return new 案件の内容(new 顧客コード(customer), product, drawing,
                new 案件の納期(画面の値.日付("受領日", received), 画面の値.日付("希望納期", due)));
    }
}
