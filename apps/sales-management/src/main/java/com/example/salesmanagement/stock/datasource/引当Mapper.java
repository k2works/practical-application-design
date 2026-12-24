package com.example.salesmanagement.stock.datasource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 引当の SQL。履歴の追記は、残数の確認とロット内連番の採りを 1 つの文で行う（ADR-019）。
 */
@Mapper
public interface 引当Mapper {

    /** 今日が null でなければ、期限が今日より前のロットを外す。 */
    List<引当候補の行> 候補を探す(@Param("商品コード") String 商品コード, @Param("今日") LocalDate 今日);

    void 引当を登録する(@Param("行") 引当の登録行 行, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("行") 引当の追記行 行, @Param("操作者") String 操作者);

    /** 残数が足りるときだけ、引当の履歴を追記する。追記した行数（0 なら足りない）を返す。 */
    int 引当を履歴に追記する(@Param("行") 引当の追記行 行, @Param("操作者") String 操作者);
    /** 引当済みのロットごとに、出庫か引当取消の履歴を追記する。移動区分は、固定の 2 つのどちらか。 */
    int 引当の続きを追記する(
            @Param("引当番号") String 引当番号, @Param("移動区分") String 移動区分,
            @Param("日時") LocalDateTime 日時, @Param("操作者") String 操作者);

    List<引当の行> 引当を探す(@Param("引当番号") String 引当番号);

    List<引当明細の行> 明細を探す(@Param("引当番号") String 引当番号);

    List<String> 引当番号を識別子で探す(@Param("識別子") String 識別子, @Param("商品コード") String 商品コード);
}
