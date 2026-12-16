package com.example.salesmanagement.sales.datasource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 売上の SQL。
 */
@Mapper
public interface 売上Mapper {

    void 売上を登録する(@Param("行") 売上の行 行, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("行") 売上明細の行 行, @Param("操作者") String 操作者);

    int 赤伝を登録する(@Param("指定") 赤伝の指定 指定, @Param("操作者") String 操作者);

    int 赤伝の明細を登録する(@Param("指定") 赤伝の指定 指定, @Param("操作者") String 操作者);

    long 売上のID(@Param("番号") String 番号);
}
