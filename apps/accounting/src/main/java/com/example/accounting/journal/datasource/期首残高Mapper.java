package com.example.accounting.journal.datasource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 期首残高の仕訳の SQL。
 */
@Mapper
public interface 期首残高Mapper {

    Integer 有効な仕訳();

    Integer 要求で探す(@Param("requestId") String 要求);

    int 件数(@Param("id") int 仕訳ID);

    void 期首残高にする(@Param("id") int 仕訳ID);
}
