package com.example.productionmanagement.sales.datasource;

import com.example.productionmanagement.sales.domain.受注;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 受注のマッパー。 */
@Mapper
public interface 受注Mapper {

    void 受注を登録する(@Param("受注") 受注 受注, @Param("操作者") String 操作者);

    void 明細を登録する(@Param("受注") 受注 受注, @Param("明細") 受注明細 明細, @Param("操作者") String 操作者);

    List<受注明細の行> 受注残();

    受注明細の行 押さえて読む(@Param("番号") 受注明細番号 番号);

    void 状態を保存する(@Param("明細") 受注明細 明細, @Param("操作者") String 操作者);
}
