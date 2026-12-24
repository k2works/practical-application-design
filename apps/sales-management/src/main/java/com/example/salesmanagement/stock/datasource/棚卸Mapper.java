package com.example.salesmanagement.stock.datasource;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 棚卸の SQL。調整の履歴は、残数の確認とロット内連番の採りを 1 つの文で行う（ADR-019）。
 */
@Mapper
public interface 棚卸Mapper {

    void 棚卸を登録する(@Param("行") 棚卸の行 行, @Param("操作者") String 操作者);

    List<棚卸の行> 棚卸を探す(@Param("棚卸番号") String 棚卸番号);

    List<帳簿の取得行> 帳簿を探す(@Param("ロケーションコード") String ロケーションコード);

    int 確定を登録する(@Param("棚卸番号") String 棚卸番号, @Param("確定日") LocalDate 確定日, @Param("操作者") String 操作者);

    List<LocalDate> 確定日を探す(@Param("棚卸番号") String 棚卸番号);

    void 明細を登録する(@Param("行") 棚卸明細の行 行, @Param("操作者") String 操作者);

    List<棚卸明細の行> 明細を探す(@Param("棚卸番号") String 棚卸番号);

    /** 残数が、見た帳簿数に等しいときだけ、調整の履歴を追記する。追記した行数（0 なら動いた）を返す。 */
    int 調整を履歴に追記する(@Param("行") 調整の行 行, @Param("操作者") String 操作者);
}
