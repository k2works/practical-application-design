package com.example.productionmanagement.skill.datasource;

import com.example.productionmanagement.skill.domain.新しいOJT実績;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** OJT のマッパー。 */
@Mapper
public interface OJTMapper {

    List<計画の行> 計画();

    void 計画を足す(@Param("行") 計画の行 行, @Param("要求") String 要求, @Param("操作者") String 操作者);

    void 計画を取り消す(@Param("番号") int 番号, @Param("操作者") String 操作者);

    List<実績の行> 実績(@Param("番号") int 番号);

    List<String> 受け持ち工程(@Param("担当") String 担当);

    void 実績を足す(@Param("実績") 新しいOJT実績 実績, @Param("要求") String 要求, @Param("操作者") String 操作者);

    void 実績を取り消す(@Param("計画") int 計画, @Param("番号") int 番号, @Param("操作者") String 操作者);
}
