package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.Repository;

/**
 * 期限の閾値の設定と、期限の通知の履歴の保管庫。通知は追記だけ。同じロットで同じ状態の通知は、1 回だけ。
 */
@Repository
public interface 期限通知リポジトリ {

    期限の閾値の設定 閾値を読む();

    /** 通知を追記する。同じロットの同じ状態の通知がすでにあれば、追記せず false を返す（同時に追記しても 1 件）。 */
    boolean 追記する(期限の通知 通知);
}
