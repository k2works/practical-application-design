package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.ログインの失敗;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 利用者のマッパー。
 */
@Mapper
public interface 利用者Mapper {

    利用者の行 利用者を探す(@Param("loginId") String loginId);

    失敗の行 失敗を排他して読む(@Param("loginId") String loginId);

    void 失敗を残す(@Param("loginId") String loginId, @Param("失敗") ログインの失敗 失敗);

    List<String> 役割を探す(@Param("loginId") String loginId);

    List<String> パスワード未設定のログインID();

    void パスワードハッシュを更新する(@Param("loginId") String loginId, @Param("hash") String hash);
    void パスワードを決めて残す(@Param("loginId") String loginId, @Param("hash") String hash);

    String 社員コードを探す(String ログインID);
}
