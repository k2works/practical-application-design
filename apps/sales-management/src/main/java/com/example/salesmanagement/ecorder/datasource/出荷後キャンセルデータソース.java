package com.example.salesmanagement.ecorder.datasource;

import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセル;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセルの一覧;
import com.example.salesmanagement.ecorder.domain.出荷後キャンセルリポジトリ;
import com.example.salesmanagement.shared.操作者の提供;
import org.springframework.stereotype.Repository;

/** 出荷後キャンセルのデータソース。追記だけを行う。 */
@Repository
public class 出荷後キャンセルデータソース implements 出荷後キャンセルリポジトリ {

    private final 出荷後キャンセルMapper mapper;
    private final 操作者の提供 操作者;

    public 出荷後キャンセルデータソース(出荷後キャンセルMapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public void 記録する(出荷後キャンセル 記録) {
        mapper.追記する(new 出荷後キャンセルの追記(記録.注文().値(), 記録.受信日時(), 操作者.ログインID()));
    }

    @Override
    public boolean 記録がある(EC注文番号 注文) {
        return mapper.記録の件数(注文.値()) > 0;
    }

    @Override
    public boolean 対応済みにする(EC注文番号 注文, java.time.LocalDateTime 対応日時) {
        return mapper.対応済みを追記する(new 対応済みの追記(注文.値(), 対応日時, 操作者.ログインID())) > 0;
    }

    @Override
    public 出荷後キャンセルの一覧 すべて() {
        return new 出荷後キャンセルの一覧(mapper.すべて().stream()
                .map(行 -> new 出荷後キャンセル(new EC注文番号(行.番号()), 行.受信日時()))
                .toList());
    }
}
