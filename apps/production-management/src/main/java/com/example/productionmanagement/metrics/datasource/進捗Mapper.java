package com.example.productionmanagement.metrics.datasource;

import com.example.productionmanagement.metrics.domain.未納品の明細;
import com.example.productionmanagement.metrics.domain.影響する受注明細;
import com.example.productionmanagement.metrics.domain.工程の進捗;
import com.example.productionmanagement.metrics.domain.指標の期間;
import com.example.productionmanagement.metrics.domain.日報の行;
import com.example.productionmanagement.metrics.domain.納品した明細;
import com.example.productionmanagement.metrics.domain.絞り込みの候補;
import com.example.productionmanagement.metrics.domain.進捗の条件;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface 進捗Mapper {

    List<工程の進捗> 工程(@Param("条件") 進捗の条件 条件, @Param("終了") LocalDate 終了);

    List<工程の進捗> ロットの工程(@Param("ロット番号") String ロット番号);

    List<影響する受注明細> 影響する受注(@Param("ロット番号") String ロット番号);

    List<日報の行> 日報(@Param("日") LocalDate 日);

    List<絞り込みの候補> 設備の候補();

    List<未納品の明細> 超過した未納品(@Param("今日") LocalDate 今日, @Param("顧客コード") String 顧客コード);

    List<納品した明細> 納品(@Param("期間") 指標の期間 期間, @Param("顧客コード") String 顧客コード);
}
