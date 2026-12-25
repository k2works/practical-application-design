package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.発注方式;
import com.example.productionmanagement.master.domain.納品先;
import com.example.productionmanagement.master.domain.納期条件区分;
import com.example.productionmanagement.master.domain.顧客;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客リポジトリ;
import com.example.productionmanagement.master.domain.顧客一覧;
import org.springframework.stereotype.Repository;

/** 顧客のデータソース。 */
@Repository
public class 顧客データソース implements 顧客リポジトリ {

    private final 顧客Mapper mapper;

    public 顧客データソース(顧客Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 顧客一覧 顧客の一覧(発注方式 方式) {
        return new 顧客一覧(mapper.顧客の一覧(方式).stream().map(顧客データソース::顧客にする).toList());
    }

    private static 顧客 顧客にする(顧客の行 行) {
        納品先 既定の納品先 = 行.納品先番号() == null ? 納品先.未定 : new 納品先(行.納品先番号(), 行.納品先名());
        return new 顧客(new 顧客コード(行.取引先コード()), 行.取引先名(),
                発注方式.valueOf(行.発注方式()), 納期条件区分.valueOf(行.納期条件区分()), 既定の納品先);
    }
}
