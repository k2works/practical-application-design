package com.example.accounting.master.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 勘定科目の SQL。
 */
@Mapper
public interface 勘定科目Mapper {

    List<勘定科目の行> すべての科目();

    void 科目を足す(新しい勘定科目の行 行);

    Integer 版を読む(@Param("code") String コード);

    int 科目を変える(@Param("row") 新しい勘定科目の行 行, @Param("valid") boolean 有効, @Param("version") int 版);

    void 階層を足す(@Param("code") String コード, @Param("path") String パス, @Param("operator") String 操作者);
}
