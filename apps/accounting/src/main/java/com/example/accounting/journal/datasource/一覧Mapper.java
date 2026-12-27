package com.example.accounting.journal.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 仕訳一覧の SQL。
 */
@Mapper
public interface 一覧Mapper {

    List<一覧の行> 一覧(@Param("filter") 一覧の抽出条件 条件, @Param("offset") int 飛ばす数, @Param("limit") Integer 件数);

    int 件数(@Param("filter") 一覧の抽出条件 条件);

    List<出力の行> 明細(@Param("filter") 一覧の抽出条件 条件);
}
