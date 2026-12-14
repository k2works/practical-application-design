package com.example.salesmanagement.retail.datasource;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 消費税率の SQL。
 */
@Mapper
@FunctionalInterface
public interface 消費税率Mapper {

    BigDecimal 税率(@Param("税率区分") String 税率区分, @Param("指定日") LocalDate 指定日);
}
