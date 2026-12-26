package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.製品の対応;
import com.example.productionmanagement.master.domain.顧客コード;
import com.example.productionmanagement.master.domain.顧客側製品コード;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 顧客別製品コードのマッパー。 */
@Mapper
public interface 製品の対応Mapper {

    List<製品の対応の行> 顧客の対応(@Param("顧客コード") 顧客コード 顧客);

    int 対応づける(@Param("顧客コード") 顧客コード 顧客, @Param("対応") 製品の対応 対応, @Param("操作者") String 操作者);

    void 外す(@Param("顧客コード") 顧客コード 顧客, @Param("顧客側") 顧客側製品コード 顧客側);
}
