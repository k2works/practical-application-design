package com.example.salesmanagement.ecorder.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 出荷後キャンセルの SQL。 */
@Mapper
public interface 出荷後キャンセルMapper {

    void 追記する(@Param("行") 出荷後キャンセルの追記 行);

    List<出荷後キャンセルの行> すべて();
}
