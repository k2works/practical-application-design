package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 棚卸明細。確定したロットごとの、帳簿数・実数・理由・備考。廃棄したロットは、実数が 0。
 * 差異 0 のロットは、理由と備考を持たない。
 */
@ValueObject
public record 棚卸明細(ロットの鍵 ロット, int 帳簿数, int 実数, 差異理由 差異理由, String 備考, boolean 廃棄) {

    /** この明細が履歴に追記する調整。差異 0 なら無い。 */
    public java.util.Optional<調整> 調整() {
        if (廃棄) {
            return java.util.Optional.of(new 調整(ロット, 移動区分.廃棄, 帳簿数));
        }
        int 差異 = 実数 - 帳簿数;
        if (差異 == 0) {
            return java.util.Optional.empty();
        }
        return java.util.Optional.of(new 調整(ロット, 差異 > 0 ? 移動区分.棚卸増 : 移動区分.棚卸減, Math.abs(差異)));
    }
}
