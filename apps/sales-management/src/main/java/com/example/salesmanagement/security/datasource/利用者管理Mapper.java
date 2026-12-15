package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.利用者の内容;
import com.example.salesmanagement.security.domain.部門;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 社員と利用者の登録と変更のマッパー。
 */
@Mapper
public interface 利用者管理Mapper {

    List<利用者管理の行> 利用者を読む(@Param("loginId") String loginId);

    List<部門> 部門を読む();

    List<String> 有効な管理者を排他して読む();

    List<String> 有効な管理者を読む();

    void 社員を足す(@Param("社員コード") String 社員コード, @Param("内容") 利用者の内容 内容, @Param("操作者") String 操作者);

    void 利用者を足す(@Param("社員コード") String 社員コード, @Param("loginId") String loginId,
            @Param("hash") String hash, @Param("操作者") String 操作者);

    void 社員を変える(@Param("内容") 利用者の内容 内容, @Param("操作者") String 操作者);

    void 役割を消す(@Param("loginId") String loginId);

    void 役割を足す(@Param("loginId") String loginId, @Param("役割") String 役割, @Param("操作者") String 操作者);

    List<String> ロックした利用者を読む(@Param("日時") LocalDateTime 日時);

    void ロックを解除する(@Param("loginId") String loginId, @Param("操作者") String 操作者);

    void 停止する(@Param("loginId") String loginId, @Param("操作者") String 操作者);
}
