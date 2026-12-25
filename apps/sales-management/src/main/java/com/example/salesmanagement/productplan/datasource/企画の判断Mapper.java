package com.example.salesmanagement.productplan.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 企画の判断の SQL。企画判断データだけを書く。 */
@Mapper
public interface 企画の判断Mapper {

    void 記録する(@Param("企画番号") String 企画番号, @Param("行") 企画の判断の行 行, @Param("操作者") String 操作者);

    List<企画の判断の行> 履歴(@Param("企画番号") String 企画番号);
}
