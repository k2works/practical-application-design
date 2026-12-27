package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.master.domain.設備コード;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 標準工程のマッパー。 */
@Mapper
public interface 標準工程Mapper {

    List<工程表の行> 工程(@Param("製品コード") 製品コード 製品コード);

    List<設備候補の行> 設備候補(@Param("製品コード") 製品コード 製品コード);

    List<金型の行> すべての金型();

    List<使用金型の行> 使用金型(@Param("製品") List<String> 製品);

    int 製品の版を進める(@Param("製品コード") 製品コード 製品コード, @Param("版") int 版, @Param("操作者") String 操作者);

    /** 削除した人は行に残らないので、変更履歴のために渡す。 */
    String 操作者を渡す(@Param("操作者") String 操作者);

    void 設備候補を除く(@Param("製品コード") 製品コード 製品コード);

    void 工程を除く(@Param("製品コード") 製品コード 製品コード);

    void 工程を登録する(@Param("工程") 登録する工程 工程);

    void 設備候補を登録する(@Param("工程") 登録する工程 工程, @Param("設備コード") 設備コード 設備コード);
}
