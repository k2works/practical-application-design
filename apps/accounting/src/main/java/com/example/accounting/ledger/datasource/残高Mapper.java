package com.example.accounting.ledger.datasource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 月次の残高の SQL。
 */
@Mapper
@FunctionalInterface
public interface 残高Mapper {

    void 足す(@Param("row") 増減の行 行, @Param("operator") String 操作者);
}
