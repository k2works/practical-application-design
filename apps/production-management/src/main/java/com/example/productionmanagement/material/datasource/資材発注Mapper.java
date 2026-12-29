package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.発注の内容;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.material.domain.資材発注;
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

    int 状態を進める(@Param("発注") 資材発注 発注, @Param("状態") String 次の状態, @Param("操作者") String 操作者);

    void 資材の在庫を作る(@Param("資材") 資材コード 資材, @Param("操作者") String 操作者);

    List<Integer> 資材の在庫を押さえる(@Param("資材") 資材コード 資材);

    void 入荷を記録する(入荷の記録 記録);

    int 取り消す(@Param("番号") 発注番号 番号, @Param("版") int 版, @Param("操作者") String 操作者);
}
