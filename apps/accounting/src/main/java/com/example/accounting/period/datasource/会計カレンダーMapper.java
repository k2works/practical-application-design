package com.example.accounting.period.datasource;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 会計年度と会計期間の SQL。
 */
@Mapper
public interface 会計カレンダーMapper {

    List<会計年度の行> すべての年度();

    List<会計期間の行> すべての期間();

    Optional<会計期間の行> 日付を含む期間(@Param("date") LocalDate 日付);

    Optional<会計期間の行> 日付を含む期間を押さえる(@Param("date") LocalDate 日付);

    void 年度を足す(@Param("row") 会計年度の行 行, @Param("operator") String 操作者);

    void 期間を足す(@Param("rows") List<会計期間の行> 行, @Param("operator") String 操作者);
}
