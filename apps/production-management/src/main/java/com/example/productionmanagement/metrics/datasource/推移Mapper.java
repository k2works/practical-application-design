package com.example.productionmanagement.metrics.datasource;

import com.example.productionmanagement.metrics.domain.推移の点;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface 推移Mapper {

    List<推移の点> 月末の在庫(@Param("最初") LocalDate 最初, @Param("次") LocalDate 次);

    List<推移の点> 段取時間(@Param("最初") LocalDate 最初, @Param("次") LocalDate 次);
}
