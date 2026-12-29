package com.example.productionmanagement.material.datasource;

import com.example.productionmanagement.master.domain.工程コード;
import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.material.domain.使用量;
import com.example.productionmanagement.material.domain.構成の行;
import com.example.productionmanagement.material.domain.構成の行一覧;
import com.example.productionmanagement.material.domain.資材コード;
import com.example.productionmanagement.material.domain.資材構成;
import com.example.productionmanagement.material.domain.資材構成リポジトリ;
import com.example.productionmanagement.shared.操作者の提供;
import org.springframework.stereotype.Repository;

/** 部品構成表のデータソース。 */
@Repository
public class 資材構成データソース implements 資材構成リポジトリ {

    private final 資材構成Mapper mapper;
    private final 操作者の提供 操作者;

    public 資材構成データソース(資材構成Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public 資材構成 構成(製品コード 製品) {
        return new 資材構成(製品, new 構成の行一覧(mapper.構成(製品).stream()
                .map(行 -> new 構成の行(new 工程コード(行.工程コード()), new 資材コード(行.資材コード()),
                        new 使用量(行.使用量())))
                .toList()));
    }

    @Override
    public boolean 足す(製品コード 製品, 構成の行 行) {
        return mapper.足す(製品, 行, 操作者.ログインID()) == 1;
    }

    /** 削除の履歴には、操作者を接続の設定で渡す。 */
    @Override
    public void 外す(製品コード 製品, 工程コード 工程, 資材コード 資材) {
        mapper.操作者を渡す(操作者.ログインID());
        mapper.外す(製品, 工程, 資材);
    }
}
