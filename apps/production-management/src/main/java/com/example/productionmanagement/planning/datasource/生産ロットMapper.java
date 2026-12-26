package com.example.productionmanagement.planning.datasource;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.planning.domain.ロット工程;
import com.example.productionmanagement.planning.domain.ロット番号;
import com.example.productionmanagement.planning.domain.生産ロット;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 生産ロットのマッパー。 */
@Mapper
public interface 生産ロットMapper {

    void ロットを登録する(@Param("ロット") 生産ロット ロット, @Param("操作者") String 操作者);

    void 工程を登録する(@Param("番号") ロット番号 番号, @Param("工程") ロット工程 工程, @Param("操作者") String 操作者);

    void 対応を登録する(@Param("ロット") 生産ロット ロット, @Param("操作者") String 操作者);

    List<対応数量の行> 未完成ロットの対応数量();
}
