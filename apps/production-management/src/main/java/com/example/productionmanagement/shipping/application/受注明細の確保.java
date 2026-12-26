package com.example.productionmanagement.shipping.application;

import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.sales.domain.受注リポジトリ;
import com.example.productionmanagement.sales.domain.受注明細;
import com.example.productionmanagement.sales.domain.受注明細番号;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/** 出荷に関わる受注明細を、行き詰まらないように、番号の順に押さえてから変える。 */
@Component
class 受注明細の確保 {

    private final 受注リポジトリ 受注の保管庫;

    受注明細の確保(受注リポジトリ 受注の保管庫) {
        this.受注の保管庫 = 受注の保管庫;
    }

    List<受注明細> 押さえる(List<受注明細番号> 番号) {
        return 番号.stream()
                .sorted(Comparator.comparing((受注明細番号 一つ) -> 一つ.受注番号().値())
                        .thenComparingInt(受注明細番号::行番号))
                .map(一つ -> 受注の保管庫.押さえて読む(一つ)
                        .orElseThrow(() -> new 業務ルール違反("受注明細を選び直してください")))
                .toList();
    }

    void 保存する(List<受注明細> 明細) {
        明細.forEach(受注の保管庫::状態を保存する);
    }
}
