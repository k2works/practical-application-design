package com.example.productionmanagement.inventory.datasource;

import com.example.productionmanagement.inventory.domain.移行在庫;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface 移行在庫Mapper {

    void 移行を待たせる();

    List<String> 在庫のある製品();

    void ロットを登録する(@Param("ロット") String ロット, @Param("在庫") 移行在庫 在庫, @Param("日時") LocalDateTime 日時,
            @Param("操作者") String 操作者);

    void 受払を記録する(@Param("ロット") String ロット, @Param("在庫") 移行在庫 在庫, @Param("日時") LocalDateTime 日時,
            @Param("操作者") String 操作者);
}
