package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.監査の絞り込み;
import com.example.salesmanagement.security.domain.監査記録;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 監査ログと監査対象設定のマッパー。
 */
@Mapper
public interface 監査Mapper {

    void 追記する(@Param("記録") 監査記録 記録);

    List<String> 記録しない操作を読む();

    List<String> 対象の表(@Param("以降") LocalDateTime 以降, @Param("より前") LocalDateTime より前);

    List<監査記録の行> 絞り込む(
            @Param("条件") 監査の絞り込み 条件, @Param("以降") LocalDateTime 以降, @Param("より前") LocalDateTime より前,
            @Param("件数") int 件数);
}
