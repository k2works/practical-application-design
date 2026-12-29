package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.発注の内容;
import com.example.productionmanagement.material.domain.発注番号;
import com.example.productionmanagement.shared.確定要求ID;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 資材発注のマッパー。 */
@Mapper
public interface 資材発注Mapper {

    int 登録する(@Param("番号") 発注番号 番号, @Param("内容") 発注の内容 内容, @Param("要求") 確定要求ID 要求,
            @Param("操作者") String 操作者);

    List<発注の行> すべての発注();

    int 取り消す(@Param("番号") 発注番号 番号, @Param("版") int 版, @Param("操作者") String 操作者);
}
