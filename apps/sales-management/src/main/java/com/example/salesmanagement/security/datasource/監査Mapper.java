package com.example.salesmanagement.security.datasource;

import com.example.salesmanagement.security.domain.監査記録;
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
}
