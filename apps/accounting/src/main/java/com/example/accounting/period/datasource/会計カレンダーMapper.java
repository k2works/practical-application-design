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

    Optional<会計期間の行> 番号の期間を押さえる(@Param("fy") int 決算期, @Param("month") int 月度);

    Optional<締めの操作の行> 最後の締めの操作(@Param("fy") int 決算期, @Param("month") int 月度);

    List<締めの操作の行> 締めの操作の履歴(@Param("fy") int 決算期, @Param("month") int 月度);

    int 最後の締めの操作の番号(@Param("fy") int 決算期, @Param("month") int 月度);

    List<会計期間の行> 差し戻されたままの期間();

    void 状態を変える(@Param("row") 会計期間の行 行, @Param("operator") String 操作者);

    void 締めの操作を足す(@Param("row") 会計期間の行 行, @Param("closing") 締めの操作の行 操作);

    void 期間を足す(@Param("rows") List<会計期間の行> 行, @Param("operator") String 操作者);
}
