package com.example.salesmanagement.ecorder.domain;

import java.time.LocalDateTime;
import org.jmolecules.ddd.annotation.ValueObject;

/** 一覧に出す EC 注文の要約。顧客と配送先（個人情報）は含めない。 */
@ValueObject
public record EC注文の要約(EC注文番号 番号, LocalDateTime 注文日時, EC注文の状態 状態, int 明細数, boolean 顧客を結んだ) {

    /** 顧客を結べる状態か（保留とキャンセルは結べない）。 */
    public boolean 顧客を結べる() {
        return 状態 != EC注文の状態.保留 && 状態 != EC注文の状態.キャンセル;
    }
}
