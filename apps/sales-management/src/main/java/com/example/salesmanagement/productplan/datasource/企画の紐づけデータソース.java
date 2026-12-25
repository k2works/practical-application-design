package com.example.salesmanagement.productplan.datasource;

import com.example.salesmanagement.productplan.domain.企画の紐づけリポジトリ;
import com.example.salesmanagement.productplan.domain.企画の商品の対応;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.紐づいたロット;
import com.example.salesmanagement.productplan.domain.紐づいたロットの一覧;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.stock.domain.ロットの鍵;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.在庫照会リポジトリ;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/**
 * 企画に紐づけるもの（ロット）のデータソース。追記だけを行う。
 */
@Repository
public class 企画の紐づけデータソース implements 企画の紐づけリポジトリ {

    private final 企画の紐づけMapper mapper;
    private final 操作者の提供 操作者;
    private final 在庫照会リポジトリ 在庫;

    public 企画の紐づけデータソース(企画の紐づけMapper mapper, 操作者の提供 操作者, 在庫照会リポジトリ 在庫) {
        this.mapper = mapper;
        this.操作者 = 操作者;
        this.在庫 = 在庫;
    }

    @Override
    public boolean ロットがある(ロットの鍵 ロット) {
        return 在庫.ロットの現況(ロット).isPresent();
    }

    @Override
    public boolean 紐づけ済み(企画番号 番号, ロットの鍵 ロット) {
        return mapper.紐づけの件数(番号.値(), ロット.商品().値(), ロット.ロット().値()) > 0;
    }

    @Override
    public void ロットを紐づける(企画番号 番号, ロットの鍵 ロット) {
        mapper.ロットを紐づける(番号.値(), ロット.商品().値(), ロット.ロット().値(), 操作者.ログインID());
    }

    @Override
    public void 商品を対応づける(企画番号 番号, 商品コード 商品) {
        mapper.商品を対応づける(番号.値(), 商品.値(), 操作者.ログインID());
    }

    @Override
    public Optional<商品コード> 対応する商品(企画番号 番号) {
        return mapper.対応する商品を探す(番号.値()).stream().findFirst().map(商品コード::new);
    }

    @Override
    public 企画の商品の対応 商品の対応の一覧() {
        return new 企画の商品の対応(mapper.商品の対応の一覧().stream()
                .collect(Collectors.toMap(行 -> new 企画番号(行.企画番号()), 行 -> new 商品コード(行.商品コード()))));
    }

    @Override
    public 紐づいたロットの一覧 紐づいたロット(企画番号 番号) {
        return new 紐づいたロットの一覧(mapper.紐づいたロットを探す(番号.値()).stream()
                .map(行 -> new ロットの鍵(new 商品コード(行.商品コード()), new ロット番号(行.ロット番号())))
                .flatMap(鍵 -> 在庫.ロットの現況(鍵).map(現況 -> new 紐づいたロット(鍵, 現況.期限(), 現況.残数())).stream())
                .toList());
    }
}
