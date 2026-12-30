package com.example.productionmanagement.metrics.datasource;

import com.example.productionmanagement.metrics.domain.製作の案件一覧;
import com.example.productionmanagement.metrics.domain.製作期間の検索;
import java.time.LocalDate;
import org.springframework.stereotype.Repository;

/** 金型製作期間のデータソース。 */
@Repository
public class 製作期間データソース implements 製作期間の検索 {

    private final 製作期間Mapper mapper;

    public 製作期間データソース(製作期間Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 製作の案件一覧 確認した案件(LocalDate から, LocalDate まで) {
        return new 製作の案件一覧(mapper.確認した案件(から, まで));
    }
}
