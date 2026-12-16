package com.example.salesmanagement.security.application;

import com.example.salesmanagement.security.domain.対象の表の一覧;
import com.example.salesmanagement.security.domain.監査の絞り込み;
import com.example.salesmanagement.security.domain.監査ログの一覧;
import com.example.salesmanagement.security.domain.監査記録リポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 監査ログを条件で絞り込んで返す（US-26）。見ること自体も、閲覧として監査へ残す。
 * 備考には、条件や見た内容を書かない（利用者の名前や顧客の番号が、さらに広がらないようにする）。
 */
@Service
public class 監査ログの照会 {

    private static final String 表 = "監査ログデータ";

    private final 監査記録リポジトリ 監査ログ;
    private final 監査の記録 監査;

    public 監査ログの照会(監査記録リポジトリ 監査ログ, 監査の記録 監査) {
        this.監査ログ = 監査ログ;
        this.監査 = 監査;
    }

    /** 画面や API に出す。 */
    @Transactional
    public 監査ログの一覧 照会する(監査の絞り込み 条件) {
        監査ログの一覧 一覧 = 監査ログ.絞り込む(条件);
        監査.記録する(監査操作.閲覧, 対象(条件), "監査ログを表示");
        return 一覧;
    }

    /** 画面の候補に出す、期間にある対象の表。記録は残さない（名前だけで、記録の内容は出さない）。 */
    @Transactional(readOnly = true)
    public 対象の表の一覧 対象の表の候補(監査の絞り込み 条件) {
        return 監査ログ.対象の表(条件.開始(), 条件.終了());
    }

    /** CSV に出す。 */
    @Transactional
    public 監査ログの一覧 出力する(監査の絞り込み 条件) {
        監査ログの一覧 一覧 = 監査ログ.絞り込む(条件);
        if (一覧.上限を超えた()) {
            throw new 業務ルール違反("記録が " + 監査ログの一覧.最大件数 + " 件を超えています。出力が途中で切れないように、期間や条件を絞ってください");
        }
        監査.記録する(監査操作.閲覧, 対象(条件), "監査ログを CSV で出力");
        return 一覧;
    }

    private static 記録の対象 対象(監査の絞り込み 条件) {
        return new 記録の対象(表, 条件.開始() + "〜" + 条件.終了());
    }
}
