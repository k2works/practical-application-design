package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.material.domain.構成の行;
import com.example.productionmanagement.material.domain.資材コード;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 部品構成表のマッパー。 */
@Mapper
public interface 資材構成Mapper {

    List<構成表の行> 構成(@Param("製品") 製品コード 製品);

    int 足す(@Param("製品") 製品コード 製品, @Param("行") 構成の行 行, @Param("操作者") String 操作者);

    String 操作者を渡す(@Param("操作者") String 操作者);

    void 外す(@Param("製品") 製品コード 製品, @Param("工程") 工程コード 工程, @Param("資材") 資材コード 資材);
}
