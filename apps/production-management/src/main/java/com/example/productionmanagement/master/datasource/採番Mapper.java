package com.example.productionmanagement.master.datasource;

import java.time.LocalDate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 採番のマッパー。 */
@FunctionalInterface
@Mapper
public interface 採番Mapper {

    採番の行 番号を取る(@Param("コード") String 採番コード, @Param("基準日") LocalDate 基準日,
            @Param("操作者") String 操作者);
}
