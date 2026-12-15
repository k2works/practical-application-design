package com.example.salesmanagement.security.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 利用者のマッパー。
 */
@Mapper
public interface 利用者Mapper {

    利用者の行 利用者を探す(@Param("loginId") String loginId);

    List<String> 役割を探す(@Param("loginId") String loginId);

    List<String> パスワード未設定のログインID();

    void パスワードハッシュを更新する(@Param("loginId") String loginId, @Param("hash") String hash);
    String 社員コードを探す(String ログインID);
}
