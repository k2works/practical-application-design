package com.example.productionmanagement.metrics.datasource;

import com.example.productionmanagement.metrics.domain.受注の条件;
import com.example.productionmanagement.metrics.domain.受注状況;
import com.example.productionmanagement.metrics.domain.受注状況の検索;
import com.example.productionmanagement.metrics.domain.受注状況一覧;
import com.example.productionmanagement.metrics.domain.工程の状況一覧;
import com.example.productionmanagement.metrics.domain.絞り込みの候補一覧;
import com.example.productionmanagement.sales.domain.受注明細状態;
import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.Arrays;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** 受注状況のデータソース。 */
@Repository
public class 受注状況データソース implements 受注状況の検索 {

    private final 受注状況Mapper mapper;

    public 受注状況データソース(受注状況Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 受注状況一覧 探す(受注の条件 条件) {
        return new 受注状況一覧(mapper.探す(条件,
                Arrays.stream(受注明細状態.values()).filter(条件.状態()::含む).toList(), 受注状況一覧.読む件数()));
    }

    @Override
    public Optional<受注状況> 読む(受注明細番号 番号) {
        return Optional.ofNullable(mapper.読む(番号));
    }

    @Override
    public 工程の状況一覧 工程の状況(受注明細番号 番号) {
        return new 工程の状況一覧(mapper.工程の状況(番号));
    }

    @Override
    public 絞り込みの候補一覧 顧客の候補() {
        return new 絞り込みの候補一覧(mapper.顧客の候補());
    }

    @Override
    public 絞り込みの候補一覧 製品の候補() {
        return new 絞り込みの候補一覧(mapper.製品の候補());
    }
}
