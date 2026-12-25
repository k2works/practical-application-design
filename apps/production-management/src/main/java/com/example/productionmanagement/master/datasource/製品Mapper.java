package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.製品;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 製品のマッパー。 */
@Mapper
public interface 製品Mapper {

    void 登録する(@Param("製品") 製品 製品, @Param("操作者") String 操作者);

    List<製品の行> すべての製品();
}
