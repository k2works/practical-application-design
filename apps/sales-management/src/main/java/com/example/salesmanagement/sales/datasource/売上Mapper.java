package com.example.salesmanagement.sales.datasource;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 売上の SQL。
 */
@Mapper
public interface 売上Mapper {

    long 合計(@Param("販路") String 販路, @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    List<売上の実績の行> 実績(@Param("販路") String 販路, @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    List<日別の実績の行> 日別の実績(@Param("販路") String 販路, @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    顧客紐づけの行 顧客紐づけ(@Param("販路") String 販路, @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    List<顧客別の購入の行> 顧客別の上位(
            @Param("販路") String 販路, @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了, @Param("件数") int 件数);

    十一位以下の行 顧客別の十一位以下(
            @Param("販路") String 販路, @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了, @Param("件数") int 件数);

    表の顧客の内訳の行 表の顧客の内訳(
            @Param("販路") String 販路, @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了);

    LocalDate 記録の開始日(@Param("販路") String 販路);

    LocalDate 最初の売上日(@Param("商品コード") String 商品コード);

    List<最初の売上日の行> 最初の売上日の一覧(@Param("商品コード") Collection<String> 商品コード);

    void 売上を登録する(@Param("行") 売上の行 行, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("行") 売上明細の行 行, @Param("操作者") String 操作者);

    int 赤伝を登録する(@Param("指定") 赤伝の指定 指定, @Param("操作者") String 操作者);

    int 赤伝の明細を登録する(@Param("指定") 赤伝の指定 指定, @Param("操作者") String 操作者);

    long 売上のID(@Param("番号") String 番号);
}
