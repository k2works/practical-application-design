package com.example.productionmanagement.production.datasource;

import java.time.LocalDateTime;

/** 完了の記録の 1 行と、訂正の状況。 */
public record 履歴の行(
        String 実績番号, int 加工数, String 担当者コード, String 不足理由, LocalDateTime 入力日時, String 作成者,
        String 訂正理由, boolean 訂正済,
        LocalDateTime 発生日時) {
}
