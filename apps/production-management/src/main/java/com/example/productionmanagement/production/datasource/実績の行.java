package com.example.productionmanagement.production.datasource;

import java.time.LocalDateTime;

/** 工程実績データの、完了の行。 */
public record 実績の行(
        String 実績番号, String 作業指示番号, int 工順, LocalDateTime 発生日時, int 加工数, Integer 段取時間,
        String 担当者コード, String 確定要求ID, String 不足理由, boolean 手直し) {
}
