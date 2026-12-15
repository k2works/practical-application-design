package com.example.salesmanagement.sales.datasource;

import java.time.LocalDate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 採番の SQL。採番の定義の行を更新して、同じ番号の種類の発番を順番にする。
 */
@Mapper
public interface 採番Mapper {

    void 順番を取る(@Param("コード") String 採番コード, @Param("日付") LocalDate 日付);

    採番の定義 定義(@Param("コード") String 採番コード);

    int 番号を進める(@Param("コード") String 採番コード, @Param("区切り") String 区切り);

    void 番号を始める(@Param("コード") String 採番コード, @Param("区切り") String 区切り);

    long 現在の番号(@Param("コード") String 採番コード, @Param("区切り") String 区切り);

    void 現在値を進める(@Param("コード") String コード);

    long 現在値(@Param("コード") String コード);
}
