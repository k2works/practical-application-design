package com.example.salesmanagement.retail.datasource;

import com.example.salesmanagement.shared.購買の条件;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 店頭販売の SQL。
 */
@Mapper
public interface 店頭販売Mapper {

    List<記録した販売の行> 確定要求IDで探す(@Param("確定要求ID") String 確定要求ID);

    void 販売を登録する(@Param("行") 店頭販売の行 行, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("行") 店頭販売明細の行 行, @Param("操作者") String 操作者);

    List<販売回数の行> 販売回数を数える(@Param("以降") LocalDateTime 以降);

    boolean 有効な購買がある(@Param("顧客コード") String 顧客コード);

    List<購買の行> 購買履歴(@Param("顧客コード") String 顧客コード, @Param("件数") int 件数);

    List<最終来店日の行> 最終来店日(@Param("顧客コード") List<String> 顧客コード);

    List<購買の実績の行> 購買の条件に合う顧客(
            @Param("条件") 購買の条件 条件, @Param("分類の商品") List<String> 分類の商品,
            @Param("ギフトの商品") List<String> ギフトの商品);

    List<販売の概要の行> その日の販売(@Param("日") LocalDate 日, @Param("件数") int 件数);

    List<String> 販売の商品(@Param("番号") String 番号);

    boolean 顧客の販売である(@Param("番号") String 番号, @Param("顧客コード") String 顧客コード);

    boolean 控え番号がある(@Param("控え番号") String 控え番号, @Param("外部システム") String 外部システム);

    boolean 同じ日時と合計の後入力がある(@Param("日時") LocalDateTime 日時, @Param("合計") long 合計);

    List<販売の明細の行> 明細(@Param("番号") String 番号);

    List<期間の明細の行> 期間の明細(
            @Param("開始") LocalDate 開始, @Param("終了") LocalDate 終了,
            @Param("終了の翌日") LocalDate 終了の翌日, @Param("件数") int 件数);

    取消の対象の行 取消の対象を探す(@Param("番号") String 番号);

    void 取消を登録する(@Param("行") 取消の行 行, @Param("操作者") String 操作者);

    long 販売のID(@Param("番号") String 番号);

    List<Long> 明細のID(@Param("販売ID") long 販売ID);
}
