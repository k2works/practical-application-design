package com.example.productionmanagement.planning.datasource;

import java.time.LocalDateTime;
import com.example.productionmanagement.planning.domain.版番号;
import com.example.productionmanagement.planning.domain.計画の版;
import com.example.productionmanagement.planning.domain.計画行;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 生産計画のマッパー。 */
@Mapper
public interface 生産計画Mapper {

    List<版の行> 週の版(@Param("開始日") LocalDate 開始日);

    void 版を登録する(@Param("版") 計画の版 版);

    void 行を登録する(@Param("番号") 版番号 番号, @Param("行") 計画行 行, @Param("操作者") String 操作者);

    boolean 確定がある(LocalDateTime 以後);
}
