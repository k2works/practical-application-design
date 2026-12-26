package com.example.productionmanagement.planning.datasource;

import java.time.LocalDate;

/** ロットと工程を結んだ行。工程の数だけ並ぶ。 */
public record ロットの行(
        String 作業指示番号, LocalDate 作業指示日, String 品目コード, int 作業指示数, String ステータス, int バージョン,
        String 受注番号, int 受注行番号, int 対応数量,
        int 工順, String 工程コード, LocalDate 予定日, String 設備コード, Integer 段取順) {
}
