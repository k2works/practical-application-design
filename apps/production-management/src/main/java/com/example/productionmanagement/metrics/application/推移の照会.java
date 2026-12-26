package com.example.productionmanagement.metrics.application;

import com.example.productionmanagement.metrics.domain.推移の月;
import com.example.productionmanagement.metrics.domain.推移の検索;
import com.example.productionmanagement.metrics.domain.推移の表;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 在庫と段取時間の推移の照会（UC-24）。 */
@Service
@Transactional(readOnly = true)
public class 推移の照会 {

    private final 推移の検索 検索;

    public 推移の照会(推移の検索 検索) {
        this.検索 = 検索;
    }

    public 在庫と段取の推移 推移(LocalDate 日) {
        推移の月 月 = 推移の月.直近(日);
        return new 在庫と段取の推移(月, 推移の表.まとめる(月, 検索.月末の在庫(月)), 推移の表.まとめる(月, 検索.段取時間(月)));
    }
}
