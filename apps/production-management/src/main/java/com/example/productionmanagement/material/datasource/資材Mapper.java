package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.資材;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 資材のマッパー。 */
@Mapper
public interface 資材Mapper {

    void 品目に登録する(@Param("資材") 資材 資材, @Param("単位コード") String 単位コード,
            @Param("操作者") String 操作者);

    void 調達条件を登録する(@Param("資材") 資材 資材, @Param("操作者") String 操作者);

    List<資材の行> すべての資材();
}
