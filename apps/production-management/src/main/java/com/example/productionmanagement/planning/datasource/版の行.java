package com.example.productionmanagement.planning.datasource;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 計画の版と、載せた工程を結んだ行。 */
public record 版の行(
        int 版番号, LocalDateTime 確定日時, String 作成者,
        String 作業指示番号, int 工順, int 作業指示数, LocalDate 予定日, String 設備コード, Integer 段取順) {
}
