package com.example.salesmanagement.stock.datasource;

import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.入荷;
import com.example.salesmanagement.stock.domain.入荷番号;
import com.example.salesmanagement.stock.domain.入荷リポジトリ;
import com.example.salesmanagement.stock.domain.ロケーション;
import com.example.salesmanagement.stock.domain.ロケーションの一覧;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.在庫ロット;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 入荷のデータソース。追記だけを行う。
 */
@Repository
public class 入荷データソース implements 入荷リポジトリ {

    private final 入荷Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 入荷データソース(入荷Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 入荷番号 入荷番号を採番する(LocalDate 日付) {
        return new 入荷番号(発番.発番する("ARRIVAL", 日付));
    }

    @Override
    public ロット番号 ロット番号を採番する(LocalDate 日付) {
        return new ロット番号(発番.発番する("LOT", 日付));
    }

    @Override
    public boolean 保管場所がある(保管場所 場所) {
        return mapper.保管場所を数える(場所.コード()) > 0;
    }

    @Override
    public ロケーションの一覧 保管場所の一覧() {
        return new ロケーションの一覧(mapper.保管場所を探す().stream()
                .map(行 -> new ロケーション(new 保管場所(行.コード()), 行.表示名())).toList());
    }

    @Override
    public void 記録する(入荷 入荷, Optional<在庫ロット> ロット, LocalDateTime 日時) {
        String ログインID = 操作者.ログインID();
        mapper.入荷を登録する(入荷の行(入荷), ログインID);
        ロット.ifPresent(l -> ロットを記録する(入荷, l, 日時, ログインID));
    }

    private void ロットを記録する(入荷 入荷, 在庫ロット ロット, LocalDateTime 日時, String ログインID) {
        String 商品 = ロット.商品コード().値();
        String 番号 = ロット.ロット番号().値();
        try {
            mapper.在庫ロットを登録する(new 在庫ロットの行(
                    商品, 番号, "入荷", 入荷.番号().値(), ロット.在庫区分().name(), ロット.温度帯().name(),
                    ロット.保管場所().コード(), ロット.期限().日()), ログインID);
        } catch (DuplicateKeyException e) {
            throw new 業務ルール違反("この商品には、同じロット番号の入荷が記録済みです: " + 番号, e);
        }
        mapper.入庫を記録する(new 入庫の行(商品, 番号, ロット.入庫数量(), 日時, 入荷.番号().値()), ログインID);
    }

    private static 入荷の行 入荷の行(入荷 入荷) {
        return new 入荷の行(
                入荷.番号().値(), 入荷.仕入先コード(), 入荷.商品コード().値(), 入荷.入荷日(), 入荷.入荷数量(),
                入荷.受入数量(), 入荷.受領区分().name(), 入荷.期限() == null ? null : 入荷.期限().日(), 入荷.理由());
    }
}
