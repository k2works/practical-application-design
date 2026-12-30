package com.example.productionmanagement.metrics.application;

import com.example.productionmanagement.metrics.domain.製作の案件一覧;
import com.example.productionmanagement.metrics.domain.製作期間の検索;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 金型製作期間の集計（US-50）。 */
@Service
public class 製作期間の照会 {

    private final 製作期間の検索 検索;

    public 製作期間の照会(製作期間の検索 検索) {
        this.検索 = 検索;
    }

    /** 終わりの日までの 12 か月に、試作を承認した案件。 */
    @Transactional(readOnly = true)
    public 製作の案件一覧 直近の案件(LocalDate 終わり) {
        return 検索.確認した案件(終わり.minusMonths(12).plusDays(1), 終わり);
    }
}
