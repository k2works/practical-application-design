package com.example.productionmanagement.production.datasource;

import java.time.LocalDateTime;
import com.example.productionmanagement.production.domain.訂正の元;
import com.example.productionmanagement.production.domain.工程の着手;
import com.example.productionmanagement.production.domain.工程実績;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 工程実績のマッパー。 */
@Mapper
public interface 工程実績Mapper {

    void 完了を登録する(@Param("実績") 工程実績 実績, @Param("入力日時") LocalDateTime 入力日時,
            @Param("操作者") String 操作者);

    void 訂正を登録する(@Param("実績") 工程実績 実績, @Param("元") 訂正の元 元,
            @Param("入力日時") LocalDateTime 入力日時, @Param("操作者") String 操作者);

    List<履歴の行> 履歴(@Param("番号") String 番号, @Param("工順") int 工順);

    void 着手を登録する(@Param("着手") 工程の着手 着手, @Param("操作者") String 操作者);

    void 着手の取消を登録する(@Param("着手") 工程の着手 着手, @Param("操作者") String 操作者);

    Optional<実績の行> 要求の実績(@Param("要求") UUID 要求);

    List<実績の行> 完了の実績(@Param("番号") List<String> 番号);

    List<終わった工順の行> 終わった工順(@Param("番号") List<String> 番号);

    List<出来高の行> 出来高(@Param("番号") List<String> 番号);

    List<着手の行> 着手の実績(@Param("番号") List<String> 番号);
}
