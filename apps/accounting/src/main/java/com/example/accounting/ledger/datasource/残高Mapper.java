package com.example.accounting.ledger.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 月次の残高の SQL。
 */
@Mapper
public interface 残高Mapper {

    List<科目の合計の行> 合計する(@Param("year") int 決算期, @Param("first") int 最初の月度, @Param("last") int 最後の月度);

    List<科目の合計の行> 前の合計(@Param("year") int 決算期, @Param("first") int 最初の月度);

    void 月初に足す(@Param("row") 増減の行 行, @Param("operator") String 操作者);

    void 足す(@Param("row") 増減の行 行, @Param("operator") String 操作者);

    void 前の月の行を足す(@Param("year") int 年度, @Param("month") int 月度, @Param("operator") String 操作者);

    void 月初を確定する(@Param("year") int 年度, @Param("month") int 月度, @Param("operator") String 操作者);

    void 月末を確定する(@Param("year") int 年度, @Param("month") int 月度);
}
