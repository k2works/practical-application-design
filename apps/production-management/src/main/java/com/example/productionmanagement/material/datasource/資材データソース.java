package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.material.domain.単位;
import com.example.productionmanagement.material.domain.調達条件;
import com.example.productionmanagement.material.domain.資材;
import com.example.productionmanagement.material.domain.資材の内容;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.material.domain.資材リポジトリ;
import com.example.productionmanagement.material.domain.資材一覧;
import com.example.productionmanagement.material.domain.資材区分;
import com.example.productionmanagement.shared.採番;
import com.example.productionmanagement.shared.操作者の提供;
import org.springframework.stereotype.Repository;

/** 資材のデータソース。 */
@Repository
public class 資材データソース implements 資材リポジトリ {

    private static final String 資材の採番コード = "MATERIAL";

    private final 資材Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 資材データソース(資材Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 資材コード 資材コードを採番する() {
        return new 資材コード(発番.発番する(資材の採番コード));
    }

    @Override
    public void 登録する(資材 資材) {
        String 登録者 = 操作者.ログインID();
        mapper.品目に登録する(資材, 資材.内容().単位().コード(), 登録者);
        mapper.調達条件を登録する(資材, 登録者);
    }

    @Override
    public 資材一覧 すべての資材() {
        return new 資材一覧(mapper.すべての資材().stream().map(資材データソース::資材にする).toList());
    }

    private static 資材 資材にする(資材の行 行) {
        return new 資材(new 資材コード(行.品目コード()), new 資材の内容(
                行.品名(),
                資材区分.valueOf(行.区分()),
                単位.選ぶ(行.単位コード()),
                new 調達条件(行.調達日数(), 行.仕入先名())));
    }
}
