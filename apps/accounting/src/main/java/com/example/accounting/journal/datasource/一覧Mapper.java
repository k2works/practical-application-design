package com.example.accounting.journal.datasource;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 仕訳一覧の SQL。
 */
@Mapper
@FunctionalInterface
public interface 一覧Mapper {

    List<一覧の行> 一覧(@Param("from") LocalDate 開始日, @Param("to") LocalDate 終了日, @Param("status") String 状態);
}
