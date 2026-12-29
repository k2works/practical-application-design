package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.資材の払出;
import com.example.productionmanagement.shared.操作者の提供;
import java.time.LocalDateTime;
import org.springframework.stereotype.Repository;

/** 資材の払出のデータソース。 */
@Repository
public class 払出データソース implements 資材の払出 {

    private final 払出Mapper mapper;
    private final 操作者の提供 操作者;

    public 払出データソース(払出Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public void 払い出す(String 実績番号, LocalDateTime 日時) {
        String 登録者 = 操作者.ログインID();
        mapper.資材の在庫を作る(実績番号, 登録者);
        mapper.資材の在庫を押さえる(実績番号);
        mapper.払い出す(実績番号, 日時, 登録者);
    }

    @Override
    public void 払い直す(String 元の実績番号, String 実績番号, LocalDateTime 日時) {
        mapper.払い出した在庫を押さえる(元の実績番号);
        新しい分を払い出す(元の実績番号, 実績番号, 日時);
        mapper.戻す(元の実績番号, 日時, 操作者.ログインID());
    }

    private void 新しい分を払い出す(String 元の実績番号, String 実績番号, LocalDateTime 日時) {
        if (mapper.加工数がない(元の実績番号)) {
            払い出す(実績番号, 日時);
            return;
        }
        mapper.比で払い出す(元の実績番号, 実績番号, 日時, 操作者.ログインID());
    }
}
