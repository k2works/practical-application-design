package com.example.productionmanagement.sales.datasource;

import java.time.LocalDateTime;
import com.example.productionmanagement.sales.domain.取込の履歴;
import com.example.productionmanagement.sales.domain.取込の明細;
import com.example.productionmanagement.sales.domain.取込の結果;
import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.発注ファイル取込;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 発注ファイル取込のマッパー。 */
@Mapper
public interface 取込Mapper {

    String 顧客を押さえる(@Param("顧客") String 顧客);

    取込の結果 要求の取込(@Param("要求") UUID 要求);

    boolean 取込済み(@Param("顧客") String 顧客, @Param("ハッシュ") String ハッシュ);

    boolean 発注日の取込がある(@Param("顧客") String 顧客, @Param("発注日") LocalDate 発注日);

    List<取込済みの行の値> 取込済みの行(@Param("顧客") String 顧客, @Param("発注日") LocalDate 発注日);

    int 取込を登録する(@Param("取込") 発注ファイル取込 取込, @Param("操作者") String 操作者);

    void 受注を登録する(@Param("受注") 受注 受注, @Param("取込") 発注ファイル取込 取込, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("受注") 受注 受注, @Param("明細") 受注明細 明細, @Param("行") 取込の明細 行,
            @Param("操作者") String 操作者);

    List<取込の履歴> 履歴(@Param("顧客") String 顧客);

    boolean 取込がある(LocalDateTime 以後);
}
