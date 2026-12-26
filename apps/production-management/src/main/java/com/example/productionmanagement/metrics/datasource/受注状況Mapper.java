package com.example.productionmanagement.metrics.datasource;

import com.example.productionmanagement.metrics.domain.受注の条件;
import com.example.productionmanagement.metrics.domain.受注状況;
import com.example.productionmanagement.metrics.domain.工程の状況;
import com.example.productionmanagement.metrics.domain.絞り込みの候補;
import com.example.productionmanagement.sales.domain.受注明細状態;
import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 受注状況のマッパー。参照だけを行う。 */
@Mapper
public interface 受注状況Mapper {

    List<受注状況> 探す(
            @Param("条件") 受注の条件 条件, @Param("状態") List<受注明細状態> 状態, @Param("件数") int 件数);

    受注状況 読む(@Param("番号") 受注明細番号 番号);

    List<工程の状況> 工程の状況(@Param("番号") 受注明細番号 番号);

    List<絞り込みの候補> 顧客の候補();

    List<絞り込みの候補> 製品の候補();
}
