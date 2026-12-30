package com.example.productionmanagement.demand.datasource;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 能力計画の材料のマッパー。 */
@Mapper
public interface 能力Mapper {

    List<標準の行> 標準();

    List<残りの行> ロットの残り(@Param("今週") LocalDate 今週);

    List<ロット済の行> ロット済(@Param("今月") LocalDate 今月);
}
