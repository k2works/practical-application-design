package com.example.salesmanagement.ecorder.domain;

import java.util.Map;
import java.util.Set;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * EC 注文の状態（引当・出荷の軸）。保留（対応表に無い商品がある）→ 取込済 → 引当待ち（在庫が足りない）／引当済 →
 * 出荷指示済 → 出荷済。キャンセルは、出荷指示済までできる終わりの状態。出荷済は、EC のキャンセルを自動では反映しない
 * （人が対応する注文として示す。G6）。
 * 顧客の結び（統合・解除）は、この状態には含めない。結びは名寄せの履歴から導く。
 * 状態の履歴に昔の「顧客確定」の行があっても、状態としては読み飛ばす（IT27 までの名残）。
 */
@ValueObject
public enum EC注文の状態 {
    保留, 取込済, 引当待ち, 引当済, 出荷指示済, 出荷済, キャンセル;

    private static final Map<EC注文の状態, Set<EC注文の状態>> 進め先 = Map.of(
            保留, Set.of(取込済, キャンセル),
            取込済, Set.of(引当済, 引当待ち, キャンセル),
            引当待ち, Set.of(引当済, キャンセル),
            引当済, Set.of(出荷指示済, キャンセル),
            出荷指示済, Set.of(出荷済, キャンセル),
            出荷済, Set.of(),
            キャンセル, Set.of());

    /** この状態から、先の状態に進められるか。 */
    public boolean 進められる(EC注文の状態 先) {
        return 進め先.get(this).contains(先);
    }

    /**
     * 顧客を結べるか。結びは引当・出荷とは別の軸なので、断るのは、保留（商品がまだ結べていない）とキャンセルだけ。
     * 引当済・出荷済でも結べる（解除したあとの結び直しのため）。
     */
    public boolean 顧客を結べる() {
        return this != 保留 && this != キャンセル;
    }

    /** 引き当てられるか。取込済か引当待ちだけ。 */
    public boolean 引き当てられる() {
        return this == 取込済 || this == 引当待ち;
    }

    /** 出荷後か。出荷後の統合の解除は、管理者だけが、理由を書いてできる。 */
    public boolean 出荷後() {
        return this == 出荷済;
    }

    /** キャンセルするとき、引当を戻す必要があるか（引当済と出荷指示済。出荷前のキャンセル。G6）。 */
    public boolean 引当を戻す必要がある() {
        return this == 引当済 || this == 出荷指示済;
    }
}
