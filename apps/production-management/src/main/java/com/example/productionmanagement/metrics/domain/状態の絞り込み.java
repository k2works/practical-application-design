package com.example.productionmanagement.metrics.domain;

import com.example.productionmanagement.sales.domain.受注明細状態;
import com.example.productionmanagement.shared.業務ルール違反;
import java.util.Arrays;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/** 受注一覧で選ぶ状態。取消は、取り消せるようにする Bolt（US-09）で足す。 */
@ValueObject
public enum 状態の絞り込み {
    受注残(受注明細状態.受注済, 受注明細状態.計画済, 受注明細状態.引当済, 受注明細状態.出荷指示済),
    すべて(受注明細状態.values()),
    受注済(受注明細状態.受注済),
    計画済(受注明細状態.計画済),
    引当済(受注明細状態.引当済),
    出荷指示済(受注明細状態.出荷指示済),
    納品済(受注明細状態.納品済);

    private final List<受注明細状態> 含む状態;

    状態の絞り込み(受注明細状態... 含む状態) {
        this.含む状態 = List.of(含む状態);
    }

    /** 画面で選ばれた名前から選ぶ。選んでいなければ、受注残にする。 */
    public static 状態の絞り込み 選ぶ(String 名前) {
        if (名前.isEmpty()) {
            return 受注残;
        }
        return Arrays.stream(values()).filter(候補 -> 候補.name().equals(名前)).findFirst()
                .orElseThrow(() -> new 業務ルール違反("状態を選んでください"));
    }

    public boolean 含む(受注明細状態 状態) {
        return 含む状態.contains(状態);
    }
}
