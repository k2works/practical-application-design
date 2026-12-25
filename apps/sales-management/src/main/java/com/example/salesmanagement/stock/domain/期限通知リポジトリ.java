package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.product.domain.温度帯;
import org.jmolecules.ddd.annotation.Repository;

/**
 * 期限の閾値の設定と、期限の通知（と既読）の保管庫。通知と既読は追記だけ。
 */
@Repository
public interface 期限通知リポジトリ {

    期限の閾値の設定 閾値を読む();

    /**
     * 日次ジョブの多重実行の防止。複数のタスクが同時に始めても 1 本だけが動くよう、排他を取る。排他は、呼んだ取引が終わるまで続く
     * （取引の外で呼ぶと、すぐに手放される）。取れたら true。ほかが持っていれば、待たずに false。
     */
    boolean 日次ジョブの排他を取る();

    /** 閾値を、行を押さえて読む。取引が終わるまで、同じことをする別の取引は待つ（同時の変更で、変更前を取り違えない）。 */
    期限の閾値の設定 閾値を押さえて読む();

    /** 閾値を変える。温度帯ごとに 1 行の設定表を更新する（変更の記録は、呼び出し側が残す）。 */
    void 閾値を変更する(温度帯 温度, int 日数);

    /** 通知を追記する。同じロットの同じ状態の通知がすでにあれば、追記せず false を返す（同時に追記しても 1 件）。 */
    boolean 追記する(期限の通知 通知);

    /** 通知の一覧（新しい順）。既読は、指定した利用者にとっての既読。 */
    通知の一覧 通知を探す(String ログインID);

    /** 通知を既読にする。すでに既読か、通知が無ければ false。 */
    boolean 既読にする(long 通知ID, String ログインID);

    long 未読の件数(String ログインID);
}
