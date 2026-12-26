package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.担当者;
import com.example.productionmanagement.master.domain.担当者コード;
import com.example.productionmanagement.master.domain.担当者リポジトリ;
import com.example.productionmanagement.master.domain.担当者一覧;
import java.time.LocalDate;
import org.springframework.stereotype.Repository;

/** 担当者のデータソース。 */
@Repository
public class 担当者データソース implements 担当者リポジトリ {

    private final 担当者Mapper mapper;

    public 担当者データソース(担当者Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 担当者一覧 有効な担当者(LocalDate 基準日) {
        return new 担当者一覧(mapper.有効な担当者(基準日).stream()
                .map(行 -> new 担当者(new 担当者コード(行.担当者コード()), 行.担当者名(), 行.部門コード()))
                .toList());
    }
}
