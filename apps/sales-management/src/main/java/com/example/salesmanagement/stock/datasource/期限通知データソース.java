package com.example.salesmanagement.stock.datasource;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.排他の空間;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.stock.domain.ロットの鍵;
import com.example.salesmanagement.stock.domain.ロット番号;
import com.example.salesmanagement.stock.domain.保管場所;
import com.example.salesmanagement.stock.domain.期限;
import com.example.salesmanagement.stock.domain.期限の状態;
import com.example.salesmanagement.stock.domain.期限の通知;
import com.example.salesmanagement.stock.domain.通知の一覧;
import com.example.salesmanagement.stock.domain.通知の行;
import com.example.salesmanagement.stock.domain.期限の閾値の設定;
import com.example.salesmanagement.stock.domain.期限通知リポジトリ;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Repository;

/**
 * 期限の閾値と通知の履歴のデータソース。通知は追記だけ。
 */
@Repository
public class 期限通知データソース implements 期限通知リポジトリ {

    /** 日次ジョブの空間の鍵：期限の確認。 */
    public static final int 期限の確認の鍵 = 1;

    private final 期限通知Mapper mapper;
    private final 操作者の提供 操作者;

    public 期限通知データソース(期限通知Mapper mapper, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.操作者 = 操作者;
    }

    /** PostgreSQL の取引つきの advisory lock。取引が終わるか、タスクが落ちて接続が切れると、自動で手放される（H2 は常に取れる）。 */
    @Override
    public boolean 日次ジョブの排他を取る() {
        return mapper.日次ジョブの排他を取る(排他の空間.日次ジョブ.値(), 期限の確認の鍵);
    }

    @Override
    public 期限の閾値の設定 閾値を読む() {
        return 設定にする(mapper.閾値を読む());
    }

    @Override
    public 期限の閾値の設定 閾値を押さえて読む() {
        return 設定にする(mapper.閾値を押さえて読む());
    }

    private static 期限の閾値の設定 設定にする(List<閾値の行> 行の一覧) {
        Map<温度帯, Integer> 日数 = new EnumMap<>(温度帯.class);
        行の一覧.forEach(行 -> 日数.put(温度帯.valueOf(行.温度帯()), 行.閾値日数()));
        return new 期限の閾値の設定(日数);
    }

    @Override
    public void 閾値を変更する(温度帯 温度, int 日数) {
        mapper.閾値を更新する(温度.name(), 日数, 操作者.ログインID());
    }

    @Override
    public 通知の一覧 通知を探す(String ログインID) {
        return new 通知の一覧(mapper.通知を探す(ログインID).stream()
                .map(行 -> new 通知の行(行.通知ID(),
                        new ロットの鍵(new 商品コード(行.商品コード()), new ロット番号(行.ロット番号())),
                        new 保管場所(行.ロケーションコード()), 期限の状態.valueOf(行.状態()), 行.通知日(), new 期限(行.期限()), 行.残数(), 行.既読()))
                .toList());
    }

    @Override
    public boolean 既読にする(long 通知ID, String ログインID) {
        // 同じ利用者が同時に押したときは、競合で 0 行になる（既読は 1 件に保たれる）。
        return mapper.既読を追記する(通知ID, ログインID, 操作者.ログインID()) == 1;
    }

    @Override
    public long 未読の件数(String ログインID) {
        return mapper.未読の件数(ログインID);
    }

    @Override
    public boolean 追記する(期限の通知 通知) {
        // 同時に流れた別のジョブが先に同じ通知を書いたときは、競合で 0 行になる（通知は 1 件に保たれる）。
        return mapper.通知を追記する(new 通知の追記行(
                通知.ロット().商品().値(), 通知.ロット().ロット().値(), 通知.状態().name(), 通知.通知日()),
                操作者.ログインID()) == 1;
    }
}
