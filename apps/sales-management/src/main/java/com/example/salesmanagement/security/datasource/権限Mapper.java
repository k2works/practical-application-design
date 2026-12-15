package com.example.salesmanagement.security.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 役割操作権限のマッパー。
 */
@Mapper
public interface 権限Mapper {

    List<権限の行> 対応を読む();

    void 役割の操作を消す(@Param("役割") String 役割);

    void 役割の操作を足す(@Param("役割") String 役割, @Param("操作") String 操作, @Param("操作者") String 操作者);
}
