package com.example.productionmanagement.master.datasource;

import com.example.productionmanagement.master.domain.設備;
import com.example.productionmanagement.master.domain.設備の内容;
import com.example.productionmanagement.master.domain.設備コード;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 設備のマッパー。 */
@Mapper
public interface 設備Mapper {

    List<設備の行> すべての設備();

    int 登録する(@Param("設備") 設備 設備, @Param("操作者") String 操作者);

    int 内容を変える(@Param("設備コード") 設備コード コード, @Param("内容") 設備の内容 内容, @Param("版") int 版,
            @Param("操作者") String 操作者);

    void 停止する(@Param("設備コード") 設備コード コード, @Param("停止日") LocalDate 停止日, @Param("操作者") String 操作者);

    void 再開する(@Param("設備コード") 設備コード コード, @Param("操作者") String 操作者);
}
