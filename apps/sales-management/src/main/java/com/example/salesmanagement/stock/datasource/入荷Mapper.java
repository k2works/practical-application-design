package com.example.salesmanagement.stock.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 在庫の SQL。
 */
@Mapper
public interface 入荷Mapper {

    int 保管場所を数える(@Param("ロケーションコード") String ロケーションコード);

    List<ロケーションの行> 保管場所を探す();

    void 入荷を登録する(@Param("行") 入荷の行 行, @Param("操作者") String 操作者);

    void 在庫ロットを登録する(@Param("行") 在庫ロットの行 行, @Param("操作者") String 操作者);

    void 入庫を記録する(@Param("行") 入庫の行 行, @Param("操作者") String 操作者);
}
