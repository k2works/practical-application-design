package com.example.productionmanagement.identity.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 利用者のマッパー。 */
@Mapper
public interface 利用者Mapper {

    利用者の行 利用者を探す(@Param("loginId") String loginId);

    List<String> 役割を探す(@Param("loginId") String loginId);

    void 初期パスワードを残す(@Param("loginId") String loginId, @Param("hash") String hash);
}
