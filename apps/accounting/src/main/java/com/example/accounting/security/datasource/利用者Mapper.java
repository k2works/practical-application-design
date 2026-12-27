package com.example.accounting.security.datasource;

import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 利用者のマッパー。
 */
@Mapper
public interface 利用者Mapper {

    利用者の行 利用者を探す(@Param("loginId") String loginId);

    利用者の行 変えるために探す(@Param("loginId") String loginId);

    void ログインの失敗を更新する(
            @Param("loginId") String loginId, @Param("count") int count, @Param("lockedAt") LocalDateTime lockedAt);

    List<String> パスワード未設定のログインID();

    void パスワードハッシュを更新する(
            @Param("loginId") String loginId, @Param("hash") String hash, @Param("done") boolean 初回設定済);
}
