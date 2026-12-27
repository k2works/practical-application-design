package com.example.accounting.master.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 取引先Mapper。
 */
@Mapper
interface 取引先Mapper {

    List<取引先の行> すべての取引先();

    void 取引先を足す(@Param("row") 取引先の行 row, @Param("operator") String operator);

    Integer 版を読む(@Param("code") String code);

    int 取引先を変える(@Param("row") 取引先の行 row, @Param("version") int version, @Param("operator") String operator);
}
