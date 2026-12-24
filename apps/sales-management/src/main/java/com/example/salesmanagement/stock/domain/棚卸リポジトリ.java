package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 棚卸の保管庫。棚卸・明細・確定・入出庫履歴の調整は、追記だけで、1 つの取引で保存する。
 * 調整の履歴は、残数が、画面で見た帳簿数に等しいときだけ追記する（開始のあとで動いたロットを、取引ごと断る）。
 */
@Repository
public interface 棚卸リポジトリ {

    棚卸番号 棚卸番号を採番する(LocalDate 日付);

    void 開始を記録する(棚卸 棚卸);

    Optional<棚卸> 探す(棚卸番号 番号);

    /** 保管場所の、残数が 1 以上のロットを、期限の早い順に。 */
    帳簿の一覧 帳簿を探す(保管場所 場所);

    boolean 確定済みか(棚卸番号 番号);

    /**
     * 確定・明細・調整の履歴を保存する。同じ棚卸の 2 回目は、確定の一意制約で止まる。
     *
     * @throws 同時の更新 同じ棚卸を同時に確定した、または同じロットに同時に書いたとき
     * @throws com.example.salesmanagement.shared.業務ルール違反 残数が、見た帳簿数と違うとき
     */
    void 確定を記録する(棚卸の確定 確定, LocalDateTime 日時);

    Optional<棚卸の確定> 確定を探す(棚卸番号 番号);
}
