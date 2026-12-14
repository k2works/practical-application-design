package com.example.salesmanagement.retail.datasource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 店頭販売の SQL。
 */
@Mapper
public interface 店頭販売Mapper {

    void 販売を登録する(@Param("行") 店頭販売の行 行, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("行") 店頭販売明細の行 行, @Param("操作者") String 操作者);
}
