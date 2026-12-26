package com.example.productionmanagement.master.datasource;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 担当者のマッパー。 */
@FunctionalInterface
@Mapper
public interface 担当者Mapper {

    List<担当者の行> 有効な担当者(@Param("基準日") LocalDate 基準日);
}
