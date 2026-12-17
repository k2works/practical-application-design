package com.example.salesmanagement.customer.application;

import com.example.salesmanagement.customer.domain.ギフト送付先;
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

/**
 * ギフト送付先を足す・直す・無効にする（US-10）。変えたことは監査へ残すが、宛名・住所・電話番号は備考に書かず、
 * 有効な件数だけを書く。
 */
@Service
public class ギフト送付先の管理 {

    // 確かめた後に、ほかの端末が変えた。判断は集まり（集約）が持ち、ここは同時の変更だけを断る。
    private static final String 同時の変更 = "ほかの端末と同時に変えたため、もう一度押してください";

    private final 顧客リポジトリ 顧客一覧;
    private final ギフト送付先リポジトリ 送付先;
    private final 監査の記録 監査;

    public ギフト送付先の管理(顧客リポジトリ 顧客一覧, ギフト送付先リポジトリ 送付先, 監査の記録 監査) {
        this.顧客一覧 = 顧客一覧;
        this.送付先 = 送付先;
        this.監査 = 監査;
    }

    @Transactional
    public void 足す(顧客番号 顧客, ギフト送付先 内容) {
        顧客がいることを確かめる(顧客);
        送付先.顧客の送付先(顧客).足せることを確かめる();
        if (!送付先.足す(顧客, 内容.宛名(), 内容.住所(), 内容.電話番号())) {
            // 確かめた後に、ほかの端末が足して上限に達した。同じ断り方で返す。
            送付先.顧客の送付先(顧客).足せることを確かめる();
            throw new 業務ルール違反("ほかの端末と同時に足したため、もう一度押してください");
        }
        記録する(顧客, 監査操作.登録, "ギフト送付先を登録");
    }

    @Transactional
    public void 直す(顧客番号 顧客, int 番号, ギフト送付先 内容) {
        顧客がいることを確かめる(顧客);
        送付先.顧客の送付先(顧客).直せることを確かめる(番号);
        if (!送付先.直す(顧客, 番号, 内容)) {
            throw new 業務ルール違反(同時の変更);
        }
        記録する(顧客, 監査操作.更新, "ギフト送付先を変更");
    }

    @Transactional
    public void 無効にする(顧客番号 顧客, int 番号) {
        顧客がいることを確かめる(顧客);
        送付先.顧客の送付先(顧客).無効にできることを確かめる(番号);
        if (!送付先.無効にする(顧客, 番号)) {
            throw new 業務ルール違反(同時の変更);
        }
        記録する(顧客, 監査操作.更新, "ギフト送付先を無効にした");
    }

    @Transactional
    public void 戻す(顧客番号 顧客, int 番号) {
        顧客がいることを確かめる(顧客);
        送付先.顧客の送付先(顧客).戻せることを確かめる(番号);
        if (!送付先.戻す(顧客, 番号)) {
            throw new 業務ルール違反(同時の変更);
        }
        記録する(顧客, 監査操作.更新, "ギフト送付先を戻した");
    }

    private void 顧客がいることを確かめる(顧客番号 顧客) {
        顧客一覧.顧客番号で探す(顧客).orElseThrow(() -> new 業務ルール違反("顧客が見つかりません"));
    }

    private void 記録する(顧客番号 顧客, 監査操作 操作, String 内容) {
        ギフト送付先の集まり 今 = 送付先.顧客の送付先(顧客);
        監査.記録する(操作, new 記録の対象("顧客マスタ", 顧客.値()), 内容 + "（有効 " + 今.有効な件数() + " 件）");
    }
}
