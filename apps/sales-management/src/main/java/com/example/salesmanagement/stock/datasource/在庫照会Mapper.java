package com.example.salesmanagement.stock.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 在庫照会の SQL。残数の式は、引当 Mapper の 1 か所のものを使う（書き写さない）。
 */
@Mapper
@FunctionalInterface
public interface 在庫照会Mapper {

    List<在庫の取得行> 探す(@Param("条件") 在庫の検索条件 条件);
}
