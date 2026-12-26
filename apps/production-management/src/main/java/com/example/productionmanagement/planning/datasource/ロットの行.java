package com.example.productionmanagement.planning.datasource;

import java.time.LocalDate;

/** ロットと工程を結んだ行。工程の数だけ並ぶ。受注との対応は別に読む。 */
public record ロットの行(
        String 作業指示番号, LocalDate 作業指示日, String 品目コード, int 作業指示数, String ステータス, int バージョン,
        int 工順, String 工程コード, LocalDate 予定日, String 設備コード, Integer 段取順, boolean 残数続行,
        int 手直し数) {
}
