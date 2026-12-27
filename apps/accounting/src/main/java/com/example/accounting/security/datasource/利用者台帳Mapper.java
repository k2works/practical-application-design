package com.example.accounting.security.datasource;

import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 利用者の台帳の SQL。
 */
@Mapper
public interface 利用者台帳Mapper {

    List<台帳の行> すべて();

    台帳の行 変えるために読む(@Param("loginId") String loginId);

    Integer 版を読む(@Param("loginId") String loginId);

    List<String> 有効な責任者を押さえる();

    void 足す(@Param("row") 台帳の行 row, @Param("hash") String hash, @Param("operator") String operator);

    void 仮のパスワードに戻す(
            @Param("loginId") String loginId, @Param("hash") String hash, @Param("operator") String operator);

    void 本人のパスワードを残す(@Param("loginId") String loginId, @Param("hash") String hash);

    void 役割を残す(
            @Param("loginId") String loginId, @Param("role") String role, @Param("operator") String operator);

    void 停止を残す(
            @Param("loginId") String loginId, @Param("at") LocalDateTime at, @Param("operator") String operator);

    void 利用の再開を残す(
            @Param("loginId") String loginId, @Param("hash") String hash, @Param("operator") String operator);

    void 氏名と連絡先を残す(@Param("loginId") String loginId, @Param("name") String 氏名,
            @Param("contact") String 連絡先, @Param("operator") String operator);
}
