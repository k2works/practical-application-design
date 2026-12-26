package com.example.productionmanagement.identity.datasource;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 利用者の登録と変更のマッパー。 */
@Mapper
public interface 利用者台帳Mapper {

    List<利用者の行> すべての利用者();

    List<部門の行> すべての部門();

    int 順番を待つ();

    int 有効な管理者の数();

    int 登録する(@Param("row") 登録する利用者 行);

    void 内容を残す(@Param("row") 登録する利用者 行);

    /** 行を消した人を、変更履歴のトリガーへ渡す。取引が終わると消える。 */
    String 操作者を渡す(@Param("operator") String operator);

    void 役割を外す(@Param("loginId") String loginId, @Param("roles") List<String> 残す役割);

    void 役割を割り当てる(
            @Param("loginId") String loginId, @Param("role") String role, @Param("operator") String operator);

    void 状態を残す(
            @Param("loginId") String loginId, @Param("status") String status, @Param("operator") String operator);

    void ロックを解く(@Param("loginId") String loginId, @Param("operator") String operator);

    void パスワードを渡し直す(
            @Param("loginId") String loginId, @Param("hash") String hash, @Param("operator") String operator);

    void ログインを切る(@Param("loginId") String loginId, @Param("operator") String operator);
}
