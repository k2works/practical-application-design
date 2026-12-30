package com.example.productionmanagement.skill.datasource;

import com.example.productionmanagement.skill.domain.作業標準;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 技能マップと作業標準のマッパー。 */
@Mapper
public interface 技能Mapper {

    List<技能の行> 技能();

    List<習熟の行> 習熟();

    int 技能を足す(@Param("名称") String 名称, @Param("操作者") String 操作者);

    void 習熟を書く(@Param("記録") 習熟の行 記録, @Param("操作者") String 操作者);

    List<作業標準> 作業標準(@Param("技能") int 技能);

    int 作業標準を足す(@Param("標準") 作業標準 標準, @Param("操作者") String 操作者);
}
