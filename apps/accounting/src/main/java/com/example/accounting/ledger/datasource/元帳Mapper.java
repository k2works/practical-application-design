package com.example.accounting.ledger.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 総勘定元帳の SQL。
 */
@Mapper
public interface 元帳Mapper {

    科目の合計の行 前の合計(@Param("filter") 元帳の抽出条件 条件);

    List<元帳の動きの行> 動き(@Param("filter") 元帳の抽出条件 条件);
}
