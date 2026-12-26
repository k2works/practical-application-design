package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.master.domain.設備コード;
import com.example.productionmanagement.master.domain.設備リポジトリ;
import com.example.productionmanagement.master.domain.設備一覧;
import org.springframework.stereotype.Repository;

/** 設備のデータソース。 */
@Repository
public class 設備データソース implements 設備リポジトリ {

    private final 設備Mapper mapper;

    public 設備データソース(設備Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 設備一覧 すべての設備() {
        return new 設備一覧(mapper.すべての設備().stream()
                .map(行 -> new 設備(new 設備コード(行.設備コード()), 行.設備名(), new 工程コード(行.工程コード())))
                .toList());
    }
}
