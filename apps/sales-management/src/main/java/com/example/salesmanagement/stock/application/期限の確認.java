package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.stock.domain.在庫の一覧;
import com.example.salesmanagement.stock.domain.在庫の絞り込み;
import com.example.salesmanagement.stock.domain.在庫の行;
import com.example.salesmanagement.stock.domain.在庫照会リポジトリ;
import com.example.salesmanagement.stock.domain.期限の状態;
import com.example.salesmanagement.stock.domain.期限の通知;
import com.example.salesmanagement.stock.domain.期限の閾値の設定;
import com.example.salesmanagement.stock.domain.期限通知リポジトリ;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 期限の確認（US-35）。今日の状態を調べて、状態が変わったロットだけを通知の履歴に追記する。
 * 何度流しても結果は同じ（同じロットの同じ状態は 1 回だけ）。流し直しても、同時に流れても、二重に通知しない。
 * 通知を作ったときだけ、監査に残す（備考に個人情報は入れない）。
 */
@Service
public class 期限の確認 {

    private final 在庫照会リポジトリ 在庫;
    private final 期限通知リポジトリ 通知;
    private final Clock 時計;
    private final 監査の記録 監査;

    public 期限の確認(在庫照会リポジトリ 在庫, 期限通知リポジトリ 通知, Clock 時計, 監査の記録 監査) {
        this.在庫 = 在庫;
        this.通知 = 通知;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    /**
     * 残数が 1 以上のロットの、今日の状態を調べて、新しく通知した件数を返す。1 つの取引で行い、先頭で排他を取る。
     * ほかのタスクが調べている間は、何もせず 0 を返す（そのタスクが通知する）。
     */
    @Transactional
    public int 今日の状態を調べて通知する() {
        if (!通知.日次ジョブの排他を取る()) {
            return 0;
        }
        LocalDate 今日 = LocalDate.now(時計);
        期限の閾値の設定 設定 = 通知.閾値を読む();
        在庫の一覧 対象 = 在庫.探す(在庫の絞り込み.なし(), 今日);
        int 通知した = 0;
        for (在庫の行 行 : 対象.行()) {
            期限の状態 状態 = 設定.状態(行, 今日);
            if (状態.通知の対象() && 通知.追記する(new 期限の通知(行.ロット(), 状態, 今日))) {
                通知した++;
            }
        }
        if (通知した > 0) {
            監査.記録する(監査操作.登録, new 記録の対象("期限通知データ", 今日.toString()), "期限の通知: " + 通知した + " ロット");
        }
        return 通知した;
    }
}
