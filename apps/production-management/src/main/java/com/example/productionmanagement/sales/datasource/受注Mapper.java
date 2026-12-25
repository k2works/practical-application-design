package com.example.productionmanagement.sales.datasource;

import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注明細;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 受注のマッパー。 */
@Mapper
public interface 受注Mapper {

    void 受注を登録する(@Param("受注") 受注 受注, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("受注") 受注 受注, @Param("明細") 受注明細 明細, @Param("操作者") String 操作者);
}
