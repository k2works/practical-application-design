package com.example.salesmanagement.productplan.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 企画に紐づけるもの（ロット）の SQL。ロットは値で指し、在庫の表は読まない。
 */
@Mapper
public interface 企画の紐づけMapper {

    int 紐づけの件数(@Param("企画番号") String 企画番号, @Param("商品コード") String 商品コード,
            @Param("ロット番号") String ロット番号);

    void ロットを紐づける(@Param("企画番号") String 企画番号, @Param("商品コード") String 商品コード,
            @Param("ロット番号") String ロット番号, @Param("操作者") String 操作者);

    List<紐づいたロットの行> 紐づいたロットを探す(@Param("企画番号") String 企画番号);

    void 商品を対応づける(@Param("企画番号") String 企画番号, @Param("商品コード") String 商品コード,
            @Param("操作者") String 操作者);

    List<String> 対応する商品を探す(@Param("企画番号") String 企画番号);

    List<企画と商品の行> 商品の対応の一覧();
}
