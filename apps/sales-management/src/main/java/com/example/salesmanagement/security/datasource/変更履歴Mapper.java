package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.変更履歴;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
@FunctionalInterface
public interface 変更履歴Mapper {

    void 追記する(@Param("履歴") 変更履歴 履歴);
}
