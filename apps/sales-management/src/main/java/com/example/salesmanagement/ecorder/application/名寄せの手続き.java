package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文の状態;
import com.example.salesmanagement.ecorder.domain.名寄せの行;
import com.example.salesmanagement.ecorder.domain.名寄せリポジトリ;
import com.example.salesmanagement.ecorder.domain.解除の理由;
import com.example.salesmanagement.shared.出荷後の統合解除の権限;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * 名寄せの行を足す手続き（統合と解除）と、その監査。取引は呼び出し側（EC顧客の統合）が持つ。
 * 出荷後の解除は、管理者だけが、理由を書いてできる。理由・氏名・電話番号・メール・住所は、監査の備考に書かない。
 */
@Component
class 名寄せの手続き {

    private static final String 対象表 = "EC顧客名寄せデータ";

    private final 名寄せリポジトリ 名寄せ;
    private final 監査の記録 監査;
    private final 出荷後の統合解除の権限 出荷後の権限;

    名寄せの手続き(名寄せリポジトリ 名寄せ, 監査の記録 監査, 出荷後の統合解除の権限 出荷後の権限) {
        this.名寄せ = 名寄せ;
        this.監査 = 監査;
        this.出荷後の権限 = 出荷後の権限;
    }

    void 統合する(EC注文 注文, 顧客番号 顧客) {
        名寄せの行 行 = 名寄せ.履歴(注文.番号()).統合する(注文.番号(), 顧客);
        名寄せ.追記する(行);
        監査.記録する(監査操作.更新, new 記録の対象(対象表, 注文.番号().値()), "EC 顧客を顧客 " + 顧客.値() + " に統合しました");
    }

    void 解除する(EC注文 注文, String 理由の入力) {
        boolean 出荷後 = 注文.状態() == EC注文の状態.出荷済;
        Optional<解除の理由> 理由 = 解除の理由.入力から(理由の入力);
        if (出荷後) {
            出荷後の解除を確かめる(理由);
        }
        名寄せの行 行 = 名寄せ.履歴(注文.番号()).解除する(注文.番号(), 理由);
        名寄せ.追記する(行);
        監査.記録する(監査操作.取消, new 記録の対象(対象表, 注文.番号().値()),
                "EC 顧客の統合を解除しました（顧客 " + 行.顧客().値() + (出荷後 ? "。出荷後" : "") + "）");
    }

    private void 出荷後の解除を確かめる(Optional<解除の理由> 理由) {
        if (!出荷後の権限.持つ()) {
            throw new 業務ルール違反("出荷後の解除は、管理者だけができます");
        }
        if (理由.isEmpty()) {
            throw new 業務ルール違反("出荷後の解除には、理由が要ります");
        }
    }
}
