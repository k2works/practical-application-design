package com.example.salesmanagement.proposal.datasource;

import java.time.LocalDateTime;

/** 提案の見出しの 1 行。 */
public record 提案の行(
        String 番号,
        LocalDateTime 提案日時,
        String 顧客コード,
        String 担当者コード,
        String 調理法,
        String 販売番号,
        String 記録要求ID) {
}
