package com.example.accounting.journal.datasource;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 要確認の仕訳の SQL。 */
@Mapper
@FunctionalInterface
public interface 要確認Mapper {

    List<要確認の行> 要確認の仕訳(@Param("from") LocalDate 開始日, @Param("to") LocalDate 終了日);
}
