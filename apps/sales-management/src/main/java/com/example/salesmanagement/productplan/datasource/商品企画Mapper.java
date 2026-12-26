package com.example.salesmanagement.productplan.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品企画の SQL。企画番号が空（null）なら、すべての企画を新しい順に返す。
 */
@Mapper
public interface 商品企画Mapper {

    void 企画を登録する(@Param("行") 企画の行 行, @Param("操作者") String 操作者);

    List<企画の行> 企画を探す(@Param("企画番号") String 企画番号);

    /** 企画を押さえる（取引の間だけの advisory lock。追記だけの表には FOR UPDATE が使えない）。 */
    List<Integer> 企画を押さえる(@Param("空間") int 空間, @Param("企画番号") String 企画番号);

    List<企画試作の行> 試作を探す(@Param("企画番号") String 企画番号);

    List<企画状態履歴の行> 状態履歴を探す(@Param("企画番号") String 企画番号);

    void 試作を登録する(@Param("行") 企画試作の行 行, @Param("操作者") String 操作者);

    void 状態履歴を登録する(@Param("行") 企画状態履歴の行 行, @Param("操作者") String 操作者);
}
