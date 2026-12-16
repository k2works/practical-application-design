package com.example.salesmanagement.retail.datasource;

import java.time.LocalDateTime;

/**
 * 店頭販売の見出しの 1 行。
 */
public record 店頭販売の行(
        String 番号,
        LocalDateTime 販売日時,
        String 担当者コード,
        long 販売金額,
        long 消費税額,
        long 販売合計,
        String 確定要求ID,
        String 顧客コード,
        String 顧客枝番,
        String 支払手段,
        boolean 後入力,
        String 外部システム,
        String 外部伝票番号) {
}
