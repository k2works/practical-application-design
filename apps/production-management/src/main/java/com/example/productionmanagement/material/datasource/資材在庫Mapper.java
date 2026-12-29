package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.資材の数え直し;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.shared.確定要求ID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 資材在庫のマッパー。 */
@Mapper
public interface 資材在庫Mapper {

    void 資材の在庫を作る(@Param("資材") 資材コード 資材, @Param("操作者") String 操作者);

    List<Integer> 資材の在庫を押さえる(@Param("資材") 資材コード 資材);

    BigDecimal 在庫数(@Param("資材") 資材コード 資材);

    List<量の行> 在庫();

    void 調整を登録する(@Param("数え直し") 資材の数え直し 数え直し, @Param("日時") LocalDateTime 日時,
            @Param("要求") 確定要求ID 要求, @Param("操作者") String 操作者);

    void 調整を受払に記録する(@Param("要求") 確定要求ID 要求, @Param("操作者") String 操作者);
}
