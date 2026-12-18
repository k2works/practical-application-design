package com.example.salesmanagement.sales.datasource;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 売上の SQL。
 */
@Mapper
public interface 売上Mapper {

    long 直営小売の合計(@Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    List<売上の実績の行> 直営小売の実績(@Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    List<日別の実績の行> 直営小売の日別の実績(@Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    顧客紐づけの行 直営小売の顧客紐づけ(@Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    List<顧客別の購入の行> 直営小売の顧客別の上位(
            @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了, @Param("件数") int 件数);

    十一位以下の行 直営小売の顧客別の十一位以下(
            @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了, @Param("件数") int 件数);

    long 直営小売の繰り返し購入の人数(@Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    long 直営小売の初めて購入した顧客の人数(@Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    void 売上を登録する(@Param("行") 売上の行 行, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("行") 売上明細の行 行, @Param("操作者") String 操作者);

    int 赤伝を登録する(@Param("指定") 赤伝の指定 指定, @Param("操作者") String 操作者);

    int 赤伝の明細を登録する(@Param("指定") 赤伝の指定 指定, @Param("操作者") String 操作者);

    long 売上のID(@Param("番号") String 番号);
}
