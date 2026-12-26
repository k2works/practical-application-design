package com.example.salesmanagement.ecorder.datasource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** EC 注文の出荷の記録の SQL。 */
@Mapper
public interface EC出荷Mapper {

    void 追記する(@Param("行") EC出荷の追記 行);

    EC出荷の行 探す(@Param("番号") String 番号);
}
