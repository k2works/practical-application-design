package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品;
import com.example.productionmanagement.master.domain.製品の内容;
import com.example.productionmanagement.master.domain.製品コード;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 製品のマッパー。 */
@Mapper
public interface 製品Mapper {

    void 登録する(@Param("製品") 製品 製品, @Param("操作者") String 操作者);

    void 標準工程を登録する(@Param("製品コード") 製品コード 製品コード, @Param("工順") int 工順,
            @Param("工程コード") 工程コード 工程コード, @Param("操作者") String 操作者);

    List<製品の行> すべての製品();

    int 内容を変える(@Param("製品コード") 製品コード 製品コード, @Param("内容") 製品の内容 内容,
            @Param("版") int 版, @Param("操作者") String 操作者);

    void 停止する(@Param("製品コード") 製品コード 製品コード, @Param("停止日") LocalDate 停止日,
            @Param("操作者") String 操作者);

    void 再開する(@Param("製品コード") 製品コード 製品コード, @Param("操作者") String 操作者);

    List<String> 標準工程(@Param("製品コード") 製品コード 製品コード);
}
