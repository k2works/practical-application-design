package com.example.accounting.period.domain;

import com.example.accounting.shared.業務ルール違反;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 期間。
 * 開始日から終了日まで。両端の日を含む。
 */
@ValueObject
public record 期間(LocalDate 開始日, LocalDate 終了日) {

    public 期間 {
        if (終了日.isBefore(開始日)) {
            throw new 業務ルール違反("期間の終了日は、開始日以降にしてください。");
        }
    }

    boolean 重なる(期間 相手) {
        return !終了日.isBefore(相手.開始日) && !相手.終了日.isBefore(開始日);
    }

    /** 開始日から、指定した月数の期間を作る。 */
    static 期間 月数で作る(LocalDate 開始日, int 月数) {
        return new 期間(開始日, 開始日.plusMonths(月数).minusDays(1));
    }
}
