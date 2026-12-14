package com.example.salesmanagement.security.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 利用者のマッパー。
 */
@Mapper
public interface 利用者Mapper {

    List<String> パスワード未設定のログインID();

    void パスワードハッシュを更新する(@Param("loginId") String loginId, @Param("hash") String hash);
}
