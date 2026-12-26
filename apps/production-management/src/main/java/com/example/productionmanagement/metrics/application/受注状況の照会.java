package com.example.productionmanagement.metrics.application;

import com.example.productionmanagement.metrics.domain.受注の条件;
import com.example.productionmanagement.metrics.domain.受注状況;
import com.example.productionmanagement.metrics.domain.受注状況の検索;
import com.example.productionmanagement.metrics.domain.受注状況一覧;
import com.example.productionmanagement.metrics.domain.工程の状況一覧;
import com.example.productionmanagement.metrics.domain.絞り込みの候補一覧;
import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 受注と出荷予定の照会（UC-03）。 */
@Service
@Transactional(readOnly = true)
public class 受注状況の照会 {

    private final 受注状況の検索 検索;

    public 受注状況の照会(受注状況の検索 検索) {
        this.検索 = 検索;
    }

    public 受注状況一覧 探す(受注の条件 条件) {
        return 検索.探す(条件);
    }

    public Optional<受注状況> 読む(受注明細番号 番号) {
        return 検索.読む(番号);
    }

    public 工程の状況一覧 工程の状況(受注明細番号 番号) {
        return 検索.工程の状況(番号);
    }

    public 絞り込みの候補一覧 顧客の候補() {
        return 検索.顧客の候補();
    }

    public 絞り込みの候補一覧 製品の候補() {
        return 検索.製品の候補();
    }
}
