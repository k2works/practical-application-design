package com.example.productionmanagement.metrics.datasource;

import com.example.productionmanagement.metrics.domain.推移の月;
import com.example.productionmanagement.metrics.domain.推移の検索;
import com.example.productionmanagement.metrics.domain.推移の点一覧;
import org.springframework.stereotype.Repository;

/** 推移のデータソース。 */
@Repository
public class 推移データソース implements 推移の検索 {

    private final 推移Mapper mapper;

    public 推移データソース(推移Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 推移の点一覧 月末の在庫(推移の月 月) {
        return new 推移の点一覧(mapper.月末の在庫(月.最初の日(), 月.次の月()));
    }

    @Override
    public 推移の点一覧 段取時間(推移の月 月) {
        return new 推移の点一覧(mapper.段取時間(月.最初の日(), 月.次の月()));
    }
}
