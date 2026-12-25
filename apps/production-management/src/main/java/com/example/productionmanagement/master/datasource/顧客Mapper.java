package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.発注方式;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 顧客のマッパー。 */
@FunctionalInterface
@Mapper
public interface 顧客Mapper {

    List<顧客の行> 顧客の一覧(@Param("方式") 発注方式 方式);
}
