package com.example.accounting.master.datasource;

import com.example.accounting.master.domain.税区分;
import com.example.accounting.master.domain.税区分の一覧;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.税区分リポジトリ;
import org.springframework.stereotype.Repository;

/**
 * 税区分のデータソース。
 */
@Repository
public class 税区分データソース implements 税区分リポジトリ {

    private final 税区分Mapper mapper;

    public 税区分データソース(税区分Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 税区分の一覧 有効な税区分() {
        return new 税区分の一覧(mapper.有効な税区分().stream()
                .map(行 -> new 税区分(new 税区分コード(行.課税取引コード()), 行.課税取引名()))
                .toList());
    }
}
