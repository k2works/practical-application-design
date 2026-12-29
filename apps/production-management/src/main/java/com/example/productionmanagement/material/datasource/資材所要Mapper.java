package com.example.productionmanagement.material.datasource;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 所要の計算のマッパー。 */
@Mapper
public interface 資材所要Mapper {

    List<量の行> 所要(@Param("今週") LocalDate 今週);

    List<量の行> 在庫();

    List<量の行> 発注残();
}
