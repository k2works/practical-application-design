package com.example.productionmanagement.material.datasource;

import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 資材の払出のマッパー。 */
@Mapper
public interface 払出Mapper {

    void 資材の在庫を作る(@Param("番号") String 実績番号, @Param("操作者") String 操作者);

    List<Integer> 資材の在庫を押さえる(@Param("番号") String 実績番号);

    void 払い出す(@Param("番号") String 実績番号, @Param("日時") LocalDateTime 日時, @Param("操作者") String 操作者);

    List<Integer> 払い出した在庫を押さえる(@Param("番号") String 実績番号);

    boolean 加工数がない(@Param("番号") String 実績番号);

    void 比で払い出す(@Param("元") String 元の実績番号, @Param("番号") String 実績番号, @Param("日時") LocalDateTime 日時,
            @Param("操作者") String 操作者);

    void 戻す(@Param("番号") String 実績番号, @Param("日時") LocalDateTime 日時, @Param("操作者") String 操作者);
}
