package com.example.productionmanagement.metrics.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** ロット × 工程の予定と実績。加工数は、完了の登録がなければ null。 */
@ValueObject
public record 工程の進捗(
        String ロット番号, String 品目コード, String 品名, int 工順, String 工程名, String 設備名,
        LocalDate 予定日, int 期待数, Integer 加工数, boolean 着手済) {

    public 進捗の状態 状態() {
        if (加工数 == null) {
            return 着手済 ? 進捗の状態.仕掛 : 進捗の状態.未着手;
        }
        return 不足している() ? 進捗の状態.一部完了 : 進捗の状態.完了;
    }

    /** 予定日を過ぎて完了がないか、完了したのに加工数が足りない（ドメインモデル 8.3）。 */
    public boolean 遅れている(LocalDate 基準日) {
        if (加工数 == null) {
            return 予定日 != null && 基準日.isAfter(予定日);
        }
        return 不足している();
    }

    private boolean 不足している() {
        return 加工数 < 期待数;
    }
}
