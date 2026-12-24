package com.example.salesmanagement.stock.datasource;

import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.ロットの鍵;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.同時の更新;
import com.example.salesmanagement.stock.domain.差異理由;
import com.example.salesmanagement.stock.domain.帳簿の一覧;
import com.example.salesmanagement.stock.domain.帳簿の行;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.期限;
import com.example.salesmanagement.stock.domain.棚卸;
import com.example.salesmanagement.stock.domain.棚卸リポジトリ;
import com.example.salesmanagement.stock.domain.棚卸の確定;
import com.example.salesmanagement.stock.domain.棚卸明細;
import com.example.salesmanagement.stock.domain.棚卸明細の一覧;
import com.example.salesmanagement.stock.domain.棚卸番号;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

/**
 * 棚卸のデータソース。追記だけを行う。二重の確定は確定データの一意制約で、動いたロットは書く文の条件で止める。
 */
@Repository
public class 棚卸データソース implements 棚卸リポジトリ {

    private final 棚卸Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 棚卸データソース(棚卸Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public 棚卸番号 棚卸番号を採番する(LocalDate 日付) {
        return new 棚卸番号(発番.発番する("STOCKTAKE", 日付));
    }

    @Override
    public void 開始を記録する(棚卸 棚卸) {
        try {
            mapper.棚卸を登録する(new 棚卸の行(棚卸.番号().値(), 棚卸.場所().コード(), 棚卸.開始日()), 操作者.ログインID());
        } catch (DuplicateKeyException e) {
            throw new 同時の更新(e);
        }
    }

    @Override
    public Optional<棚卸> 探す(棚卸番号 番号) {
        return mapper.棚卸を探す(番号.値()).stream().findFirst()
                .map(行 -> new 棚卸(new 棚卸番号(行.棚卸番号()), new 保管場所(行.ロケーションコード()), 行.開始日()));
    }

    @Override
    public 帳簿の一覧 帳簿を探す(保管場所 場所) {
        return new 帳簿の一覧(mapper.帳簿を探す(場所.コード()).stream()
                .map(行 -> new 帳簿の行(鍵(行.商品コード(), 行.ロット番号()), new 期限(行.期限()), 行.残数()))
                .toList());
    }

    @Override
    public boolean 確定済みか(棚卸番号 番号) {
        return !mapper.確定日を探す(番号.値()).isEmpty();
    }

    @Override
    public void 確定を記録する(棚卸の確定 確定, LocalDateTime 日時) {
        String ログインID = 操作者.ログインID();
        String 番号 = 確定.番号().値();
        try {
            if (mapper.確定を登録する(番号, 確定.確定日(), ログインID) == 0) {
                throw new 業務ルール違反("棚卸 " + 番号 + " がありません");
            }
            for (棚卸明細 明細 : 確定.明細().明細()) {
                mapper.明細を登録する(new 棚卸明細の行(
                        番号, 明細.ロット().商品().値(), 明細.ロット().ロット().値(), 明細.帳簿数(), 明細.実数(),
                        明細.差異理由() == null ? null : 明細.差異理由().name(), 明細.備考(), 明細.廃棄()), ログインID);
                調整を追記する(番号, 明細, 日時, ログインID);
            }
        } catch (DuplicateKeyException e) {
            throw new 同時の更新(e);
        }
    }

    private void 調整を追記する(String 番号, 棚卸明細 明細, LocalDateTime 日時, String ログインID) {
        明細.調整().ifPresent(調整 -> {
            int 件数 = mapper.調整を履歴に追記する(new 調整の行(
                    番号, 調整.ロット().商品().値(), 調整.ロット().ロット().値(), 調整.区分().name(),
                    調整.数量(), 明細.帳簿数(), 日時), ログインID);
            断る(件数 == 0, 調整.ロット().表示());
        });
    }

    private static void 断る(boolean 動いた, String ロット) {
        if (動いた) {
            throw new 業務ルール違反("ロット " + ロット + " の残数が、棚卸の開始のあとで動きました。もう一度、数え直してください");
        }
    }
    @Override
    public Optional<棚卸の確定> 確定を探す(棚卸番号 番号) {
        return mapper.確定日を探す(番号.値()).stream().findFirst()
                .map(確定日 -> new 棚卸の確定(番号, 確定日, new 棚卸明細の一覧(mapper.明細を探す(番号.値()).stream()
                        .map(行 -> new 棚卸明細(
                                鍵(行.商品コード(), 行.ロット番号()), 行.帳簿数(), 行.実数(),
                                行.差異理由() == null ? null : 差異理由.valueOf(行.差異理由()), 行.備考(), 行.廃棄()))
                        .toList())));
    }

    private static ロットの鍵 鍵(String 商品コード, String ロット番号) {
        return new ロットの鍵(new 商品コード(商品コード), new ロット番号(ロット番号));
    }
}
