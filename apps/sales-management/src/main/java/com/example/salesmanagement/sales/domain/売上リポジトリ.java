package com.example.salesmanagement.sales.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 売上の記録。
 */
@Repository
public interface 売上リポジトリ {

    void 計上する(売上 売上);

    /**
     * 店頭販売から起こした売上を、赤伝で打ち消す。元の売上は残し、金額と数量の符号を逆にした伝票を追記する。
     * 黒伝は作らない（取消だけ）。打ち消した赤伝の ID を返す。
     */
    long 打ち消す(long 元の販売ID, LocalDate 計上日, String 担当者コード);
}
