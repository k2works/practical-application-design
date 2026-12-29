package com.example.salesmanagement.ecorder.datasource;

import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 配送依頼の出力の SQL。 */
@Mapper
public interface 配送依頼出力Mapper {

    List<String> 出力済み(@Param("番号") List<String> 番号);

    void 追記する(@Param("番号") String 番号, @Param("日時") LocalDateTime 日時, @Param("操作者") String 操作者);
}
