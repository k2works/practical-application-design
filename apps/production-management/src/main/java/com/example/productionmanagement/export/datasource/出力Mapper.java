package com.example.productionmanagement.export.datasource;

import java.time.LocalDate;
import java.util.Map;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 出力するデータのマッパー。列の順に、文字列にした値を返す。 */
@Mapper
public interface 出力Mapper {

    List<Map<String, String>> results(@Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    List<Map<String, String>> products(@Param("終了") LocalDate 終了);

    List<Map<String, String>> materials(@Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);
}
