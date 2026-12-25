package com.example.salesmanagement.productplan.datasource;

import com.example.salesmanagement.productplan.domain.企画の写真リポジトリ;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.写真のある試作の一覧;
import com.example.salesmanagement.productplan.domain.写真の種類;
import com.example.salesmanagement.productplan.domain.試作の写真;
import com.example.salesmanagement.shared.操作者の提供;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * 試作の写真のデータソース。追記だけを行う。
 */
@Repository
public class 企画の写真データソース implements 企画の写真リポジトリ {

    private final 企画の写真Mapper mapper;
    private final 操作者の提供 操作者;

    public 企画の写真データソース(企画の写真Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    @Override
    public void 写真を残す(企画番号 番号, 試作の写真 写真) {
        mapper.写真を残す(番号.値(), 写真.種類().name(), 写真.内容(), 操作者.ログインID());
    }

    @Override
    public Optional<試作の写真> 写真を探す(企画番号 番号, int 試作の連番) {
        return mapper.種類を探す(番号.値(), 試作の連番).stream().findFirst()
                .flatMap(種類 -> mapper.内容を探す(番号.値(), 試作の連番).stream().findFirst()
                        .map(内容 -> 試作の写真.復元する(写真の種類.valueOf(種類), 内容)));
    }

    @Override
    public 写真のある試作の一覧 写真のある試作(企画番号 番号) {
        return new 写真のある試作の一覧(mapper.連番を探す(番号.値()));
    }
}
