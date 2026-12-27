package com.example.accounting.master.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 製品Mapper。
 */
@Mapper
interface 製品Mapper {

    List<製品の行> すべての製品();

    List<製品系列の行> すべての系列();

    void 系列を足す(@Param("code") String code, @Param("name") String name, @Param("operator") String operator);

    void 製品を足す(@Param("row") 製品の行 row, @Param("operator") String operator);

    Integer 版を読む(@Param("code") String code);

    int 製品を変える(@Param("row") 製品の行 row, @Param("version") int version, @Param("operator") String operator);
}
