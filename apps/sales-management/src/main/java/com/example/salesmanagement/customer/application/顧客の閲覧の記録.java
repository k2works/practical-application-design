package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.顧客;
import com.example.salesmanagement.customer.domain.顧客の一覧;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import org.springframework.stereotype.Service;

/**
 * 顧客の個人情報を画面に表示したことを、顧客ごとに監査へ残す（US-09 の閲覧の監査と同じ考え方）。
 * 氏名や電話番号は、備考に書かない。
 */
@Service
public class 顧客の閲覧の記録 {

    private final 監査の記録 監査;

    public 顧客の閲覧の記録(監査の記録 監査) {
        this.監査 = 監査;
    }

    public void 検索の候補として表示した(顧客の一覧 候補) {
        for (顧客 顧客 : 候補) {
            監査.記録する(監査操作.閲覧, new 記録の対象("顧客マスタ", 顧客.顧客番号().値()), "顧客検索の候補として表示");
        }
    }

    public void 候補として表示した(顧客の一覧 候補) {
        for (顧客 顧客 : 候補) {
            監査.記録する(監査操作.閲覧, new 記録の対象("顧客マスタ", 顧客.顧客番号().値()), "同一人物の候補として表示");
        }
    }
}
