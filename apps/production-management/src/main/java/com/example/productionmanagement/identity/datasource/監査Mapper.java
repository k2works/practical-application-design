package com.example.productionmanagement.identity.datasource;

import com.example.productionmanagement.identity.domain.監査記録;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 監査ログのマッパー。 */
@Mapper
// 照会のメソッドを後で足すため、関数としては使わない。
@SuppressWarnings("PMD.ImplicitFunctionalInterface")
public interface 監査Mapper {

    void 記録する(@Param("記録") 監査記録 記録);
}
