package com.example.productionmanagement.diemaking.domain;

import com.example.productionmanagement.master.domain.担当者コード;
import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/** 案件の 1 つの工程の予定日、担当、実績日。決めていない項目は null。 */
@ValueObject
public record 工程の日程(案件の工程 工程, LocalDate 予定日, 担当者コード 担当, LocalDate 実績日) {

    public boolean 終わった() {
        return 実績日 != null;
    }

    /** 予定日を過ぎても終わっていない。 */
    public boolean 遅れ(LocalDate 今日) {
        return !終わった() && 予定日 != null && 予定日.isBefore(今日);
    }

    工程の日程 予定を変える(LocalDate 日, 担当者コード だれ) {
        return new 工程の日程(工程, 日, だれ, 実績日);
    }

    工程の日程 実績を入れる(LocalDate 日, 担当者コード だれ) {
        return new 工程の日程(工程, 予定日, だれ, 日);
    }
}
