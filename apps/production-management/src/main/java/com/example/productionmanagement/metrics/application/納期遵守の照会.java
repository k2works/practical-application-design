package com.example.productionmanagement.metrics.application;

import java.time.LocalDate;
import com.example.productionmanagement.metrics.domain.未納品の明細一覧;
import com.example.productionmanagement.metrics.domain.受注状況の検索;
import com.example.productionmanagement.metrics.domain.指標の期間;
import com.example.productionmanagement.metrics.domain.納品した明細一覧;
import com.example.productionmanagement.metrics.domain.納品の検索;
import com.example.productionmanagement.metrics.domain.絞り込みの候補一覧;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 期間と顧客ごとの納期遵守率の照会（UC-24）。 */
@Service
@Transactional(readOnly = true)
public class 納期遵守の照会 {

    private final 納品の検索 検索;
    private final 受注状況の検索 候補の検索;

    public 納期遵守の照会(納品の検索 検索, 受注状況の検索 候補の検索) {
        this.検索 = 検索;
        this.候補の検索 = 候補の検索;
    }

    public 納品した明細一覧 探す(指標の期間 期間, String 顧客コード) {
        return 検索.探す(期間, 顧客コード);
    }

    public 未納品の明細一覧 超過した未納品(LocalDate 今日, String 顧客コード) {
        return 検索.超過した未納品(今日, 顧客コード);
    }

    public 絞り込みの候補一覧 顧客の候補() {
        return 候補の検索.顧客の候補();
    }
}
