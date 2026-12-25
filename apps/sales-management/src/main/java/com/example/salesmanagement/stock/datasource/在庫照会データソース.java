package com.example.salesmanagement.stock.datasource;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.stock.domain.ロットの鍵;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.ロットの現況;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.在庫の一覧;
import com.example.salesmanagement.stock.domain.在庫の絞り込み;
import com.example.salesmanagement.stock.domain.在庫の行;
import com.example.salesmanagement.stock.domain.在庫区分;
import com.example.salesmanagement.stock.domain.在庫照会リポジトリ;
import com.example.salesmanagement.stock.domain.冷凍在庫の推移;
import com.example.salesmanagement.stock.domain.期限;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * 在庫照会のデータソース。読むだけ。
 */
@Repository
public class 在庫照会データソース implements 在庫照会リポジトリ {

    private final 在庫照会Mapper mapper;

    public 在庫照会データソース(在庫照会Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public 在庫の一覧 探す(在庫の絞り込み 条件, LocalDate 今日) {
        在庫の検索条件 検索 = new 在庫の検索条件(
                条件.温度帯().map(温度帯::name).orElse(null), 条件.区分().map(在庫区分::name).orElse(null),
                条件.商品().map(商品コード::値).orElse(null), 条件.場所().map(保管場所::コード).orElse(null),
                条件.期限の上限(今日).orElse(null));
        return new 在庫の一覧(mapper.探す(検索).stream().map(在庫照会データソース::行).toList());
    }

    @Override
    public Optional<ロットの現況> ロットの現況(ロットの鍵 ロット) {
        return mapper.ロットを探す(ロット.商品().値(), ロット.ロット().値()).stream().findFirst()
                .map(行 -> new ロットの現況(行.期限(), 行.残数()));
    }

    @Override
    public 冷凍在庫の推移 冷凍在庫の推移を求める(LocalDate 今日) {
        return 冷凍在庫の推移.求める(今日, 推移の週数, mapper::冷凍の残数の合計);
    }

    private static 在庫の行 行(在庫の取得行 取得) {
        return new 在庫の行(
                new ロットの鍵(new 商品コード(取得.商品コード()), new ロット番号(取得.ロット番号())),
                new 保管場所(取得.ロケーションコード()), 温度帯.valueOf(取得.温度帯()), 在庫区分.valueOf(取得.在庫区分()),
                new 期限(取得.期限()), 取得.残数());
    }
}
