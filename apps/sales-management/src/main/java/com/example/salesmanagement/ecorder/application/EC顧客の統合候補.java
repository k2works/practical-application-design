package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.customer.domain.顧客リポジトリ;
import com.example.salesmanagement.customer.domain.顧客識別;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.名寄せリポジトリ;
import com.example.salesmanagement.ecorder.domain.統合の手がかり;
import com.example.salesmanagement.ecorder.domain.統合の候補の一覧;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** EC 注文の顧客と同じ人かもしれない既存の顧客を探す（US-37）。候補は人が確定し、自動では統合しない。 */
@Service
@Transactional(readOnly = true)
public class EC顧客の統合候補 {

    private final EC注文リポジトリ 注文一覧;
    private final 名寄せリポジトリ 名寄せ;
    private final 顧客リポジトリ 顧客一覧;

    public EC顧客の統合候補(EC注文リポジトリ 注文一覧, 名寄せリポジトリ 名寄せ, 顧客リポジトリ 顧客一覧) {
        this.注文一覧 = 注文一覧;
        this.名寄せ = 名寄せ;
        this.顧客一覧 = 顧客一覧;
    }

    /** いまの統合先（統合していなければ空）。 */
    public java.util.Optional<顧客番号> 統合先(EC注文番号 番号) {
        return 名寄せ.履歴(番号).現在の統合先();
    }

    /** 電話番号が一致する顧客と、メールが一致する統合済みの顧客。氏名だけの一致は候補にしない。 */
    public 統合の候補の一覧 探す(EC注文番号 番号) {
        統合の手がかり 手がかり = 統合の手がかり.から(注文一覧.探す(番号)
                .orElseThrow(() -> new 業務ルール違反("EC 注文が見つかりません")).内容().顧客());
        List<顧客番号> 電話で = 手がかり.電話()
                .map(電話 -> 顧客一覧.同じ識別の顧客を探す(new 顧客識別(電話, null)).顧客番号の一覧().map(顧客番号::new).toList())
                .orElse(List.of());
        return 統合の候補の一覧.作る(電話で, 名寄せ.メールが一致する統合済みの顧客(手がかり.メール()).並び());
    }
}
