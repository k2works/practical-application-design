package com.example.productionmanagement.metrics.datasource;

import com.example.productionmanagement.metrics.domain.製作の案件;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 金型製作期間のマッパー。 */
@Mapper
@FunctionalInterface
public interface 製作期間Mapper {

    List<製作の案件> 確認した案件(@Param("から") LocalDate から, @Param("まで") LocalDate まで);
}
