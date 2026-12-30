package com.example.productionmanagement.quality.datasource;

import com.example.productionmanagement.quality.domain.不良;
import com.example.productionmanagement.quality.domain.不良の残り;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 不良の記録のマッパー。 */
@Mapper
public interface 不良Mapper {

    List<不良の残り> 検査(@Param("番号") String 番号);

    void 押さえる(@Param("番号") String 番号);

    int 要求の数(@Param("要求") String 要求);

    void 足す(@Param("記録") 不良 記録, @Param("区分") String 区分, @Param("要求") String 要求,
            @Param("操作者") String 操作者);

    List<不良の傾向の行> 傾向(@Param("から") LocalDate から);
}
