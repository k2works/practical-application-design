package com.example.productionmanagement.production.datasource;

import java.time.LocalDateTime;

/** 工程実績データの、着手の行。 */
public record 着手の行(
        String 実績番号, String 作業指示番号, int 工順, LocalDateTime 発生日時, String 担当者コード, String 確定要求ID) {
}
