package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.工程;
import com.example.productionmanagement.master.domain.工程の内容;
import com.example.productionmanagement.master.domain.工程コード;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 工程のマッパー。 */
@Mapper
public interface 工程Mapper {

    List<工程の行> すべての工程();

    List<場所の行> 工程を行う場所();

    void 登録する(@Param("工程") 工程 工程, @Param("操作者") String 操作者);

    int 内容を変える(@Param("工程コード") 工程コード コード, @Param("内容") 工程の内容 内容, @Param("版") int 版,
            @Param("操作者") String 操作者);
}
