package com.example.productionmanagement.diemaking.datasource;

import com.example.productionmanagement.diemaking.domain.新しい金型;
import com.example.productionmanagement.diemaking.domain.金型案件;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 金型製作案件のマッパー。 */
@Mapper
public interface 金型案件Mapper {

    List<案件の行> 案件(@Param("番号") String 番号);

    List<日程の行> 日程(@Param("番号") String 番号);

    List<記録の行> 記録(@Param("番号") String 番号);

    void 案件を足す(@Param("案件") 金型案件 案件, @Param("操作者") String 操作者);

    void 工程を足す(@Param("番号") String 番号, @Param("工程") String 工程, @Param("操作者") String 操作者);

    int 案件を直す(@Param("案件") 金型案件 案件, @Param("状態") String 状態, @Param("操作者") String 操作者);

    void 工程を直す(@Param("番号") String 番号, @Param("日程") 日程の行 日程, @Param("操作者") String 操作者);

    void 記録を足す(@Param("番号") String 番号, @Param("記録") 記録の行 記録, @Param("操作者") String 操作者);

    int 金型を使う工程の数(@Param("製品") String 製品, @Param("金型") String 金型);

    void 金型を足す(@Param("金型") 新しい金型 金型, @Param("操作者") String 操作者);
}
