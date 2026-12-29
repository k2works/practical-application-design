package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.在庫一覧;
import com.example.productionmanagement.material.domain.資材の数え直し;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.material.domain.資材在庫リポジトリ;
import com.example.productionmanagement.shared.操作者の提供;
import com.example.productionmanagement.shared.確定要求ID;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/** 資材在庫のデータソース。 */
@Repository
public class 資材在庫データソース implements 資材在庫リポジトリ {

    private final 資材在庫Mapper mapper;
    private final 操作者の提供 操作者;

    public 資材在庫データソース(資材在庫Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public BigDecimal 押さえて数える(資材コード 資材) {
        mapper.資材の在庫を作る(資材, 操作者.ログインID());
        mapper.資材の在庫を押さえる(資材);
        return mapper.在庫数(資材);
    }

    @Override
    public 在庫一覧 在庫() {
        return new 在庫一覧(mapper.在庫().stream()
                .collect(Collectors.toMap(行 -> new 資材コード(行.資材コード()), 量の行::量)));
    }

    @Override
    public void 調整する(資材の数え直し 数え直し, LocalDateTime 日時, 確定要求ID 要求) {
        String 登録者 = 操作者.ログインID();
        mapper.調整を登録する(数え直し, 日時, 要求, 登録者);
        mapper.調整を受払に記録する(要求, 登録者);
    }
}
