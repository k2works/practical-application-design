package com.example.salesmanagement.sales.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 売上の記録。
 */
@Repository
public interface 売上リポジトリ {

    void 計上する(売上 売上);

    /** 期間に計上された、直営小売の売上合計（税込）。赤伝は負なので、取消は打ち消された値になる。 */
    long 直営小売の合計(集計期間 期間);

    /** 期間に計上された、直営小売の売上を、商品と単位ごとに。赤伝を引き、合計が 0 の行は除く。 */
    売上の実績の一覧 直営小売の実績(集計期間 期間);

    /** 期間に計上された、直営小売の売上を、売上日・商品・単位ごとに。赤伝を引き、合計が 0 の行は除く。 */
    日別の実績の一覧 直営小売の日別の実績(集計期間 期間);

    /**
     * 店頭販売から起こした売上を、赤伝で打ち消す。元の売上は残し、金額と数量の符号を逆にした伝票を追記する。
     * 黒伝は作らない（取消だけ）。打ち消した赤伝の ID を返す。
     */
    long 打ち消す(long 元の販売ID, LocalDate 計上日, String 担当者コード);
}
