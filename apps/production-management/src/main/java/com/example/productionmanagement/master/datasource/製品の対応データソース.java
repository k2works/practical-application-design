package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.製品の対応;
import com.example.productionmanagement.master.domain.製品の対応リポジトリ;
import com.example.productionmanagement.master.domain.製品の対応一覧;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客側製品コード;
import com.example.productionmanagement.shared.操作者の提供;
import org.springframework.stereotype.Repository;

/** 顧客別製品コードのデータソース。 */
@Repository
public class 製品の対応データソース implements 製品の対応リポジトリ {

    private final 製品の対応Mapper mapper;
    private final 操作者の提供 操作者;

    public 製品の対応データソース(製品の対応Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 製品の対応一覧 顧客の対応(顧客コード 顧客) {
        return new 製品の対応一覧(mapper.顧客の対応(顧客).stream()
                .map(行 -> new 製品の対応(new 顧客側製品コード(行.顧客側製品コード()), new 製品コード(行.品目コード())))
                .toList());
    }

    @Override
    public boolean 対応づける(顧客コード 顧客, 製品の対応 対応) {
        return mapper.対応づける(顧客, 対応, 操作者.ログインID()) == 1;
    }

    @Override
    public void 外す(顧客コード 顧客, 顧客側製品コード 顧客側) {
        mapper.外す(顧客, 顧客側);
    }
}
