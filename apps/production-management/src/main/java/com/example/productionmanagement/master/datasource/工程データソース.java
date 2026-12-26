package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.工程リポジトリ;
import com.example.productionmanagement.master.domain.工程一覧;
import org.springframework.stereotype.Repository;

/** 工程のデータソース。 */
@Repository
public class 工程データソース implements 工程リポジトリ {

    private final 工程Mapper mapper;

    public 工程データソース(工程Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 工程一覧 すべての工程() {
        return new 工程一覧(mapper.すべての工程().stream()
                .map(行 -> new 工程(new 工程コード(行.工程コード()), 行.工程名()))
                .toList());
    }
}
