package com.example.salesmanagement.retail.datasource;

import com.example.salesmanagement.retail.domain.消費税率リポジトリ;
import com.example.salesmanagement.shared.税率区分;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import org.springframework.stereotype.Repository;

/**
 * 消費税率のデータソース。
 */
@Repository
public class 消費税率データソース implements 消費税率リポジトリ {

    private final 消費税率Mapper mapper;

    public 消費税率データソース(消費税率Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public BigDecimal 税率(税率区分 税率区分, LocalDate 指定日) {
        return Objects.requireNonNull(mapper.税率(税率区分.name(), 指定日), "消費税率が登録されていません");
    }
}
