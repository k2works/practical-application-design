package com.example.productionmanagement.demand.datasource;

import com.example.productionmanagement.demand.domain.予測の明細;
import com.example.productionmanagement.demand.domain.予測の版;
import com.example.productionmanagement.demand.domain.発注超過;
import com.example.productionmanagement.demand.domain.需要;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 販売予測と需要計画のマッパー。 */
@Mapper
public interface 需要計画Mapper {

    int 版を登録する(@Param("版") 予測の版 版, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("版") 予測の版 版, @Param("明細") 予測の明細 明細, @Param("操作者") String 操作者);

    List<需要の行> 需要(@Param("今月") LocalDate 今月);

    int 確定を足す(@Param("需要") 需要 需要, @Param("数量") int 数量, @Param("操作者") String 操作者);

    int 確定を直す(@Param("需要") 需要 需要, @Param("数量") int 数量, @Param("操作者") String 操作者);

    List<発注超過> 発注超過(@Param("今月") LocalDate 今月);
}
