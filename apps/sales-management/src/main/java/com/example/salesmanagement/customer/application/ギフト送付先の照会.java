package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.ギフト送付先の集まり;
import com.example.salesmanagement.customer.domain.ギフト送付先リポジトリ;
import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ギフト送付先の一覧を開く（US-10）。住所・電話番号を表示するので、開いたことを監査へ残す。 */
@Service
public class ギフト送付先の照会 {

    private final 顧客リポジトリ 顧客一覧;
    private final ギフト送付先リポジトリ 送付先;
    private final 監査の記録 監査;

    public ギフト送付先の照会(顧客リポジトリ 顧客一覧, ギフト送付先リポジトリ 送付先, 監査の記録 監査) {
        this.顧客一覧 = 顧客一覧;
        this.送付先 = 送付先;
        this.監査 = 監査;
    }

    @Transactional
    public ギフト送付先の集まり 開く(顧客番号 顧客) {
        顧客一覧.顧客番号で探す(顧客).orElseThrow(() -> new 業務ルール違反("顧客が見つかりません"));
        監査.記録する(監査操作.閲覧, new 記録の対象("顧客マスタ", 顧客.値()), "ギフト送付先を表示");
        return 送付先.顧客の送付先(顧客);
    }

    /** 詳細の画面に出す件数。個人情報は出さないので、監査には残さない。 */
    @Transactional(readOnly = true)
    public int 有効な件数(顧客番号 顧客) {
        return 送付先.顧客の送付先(顧客).有効な件数();
    }
}
