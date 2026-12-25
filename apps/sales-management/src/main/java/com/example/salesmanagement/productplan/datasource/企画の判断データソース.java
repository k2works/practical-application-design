package com.example.salesmanagement.productplan.datasource;

import com.example.salesmanagement.productplan.domain.企画の判断;
import com.example.salesmanagement.productplan.domain.企画の判断の一覧;
import com.example.salesmanagement.productplan.domain.企画の判断リポジトリ;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.判断の区分;
import com.example.salesmanagement.shared.操作者の提供;
import org.springframework.stereotype.Repository;

/** 企画の判断のデータソース。追記だけを行う。 */
@Repository
public class 企画の判断データソース implements 企画の判断リポジトリ {

    private final 企画の判断Mapper mapper;
    private final 操作者の提供 操作者;

    public 企画の判断データソース(企画の判断Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public void 記録する(企画番号 番号, 企画の判断 判断) {
        mapper.記録する(番号.値(), new 企画の判断の行(判断.区分().name(), 判断.理由(), 判断.日時()), 操作者.ログインID());
    }

    @Override
    public 企画の判断の一覧 履歴(企画番号 番号) {
        return new 企画の判断の一覧(mapper.履歴(番号.値()).stream()
                .map(行 -> new 企画の判断(判断の区分.名称から(行.区分()), 行.理由(), 行.日時())).toList());
    }
}
