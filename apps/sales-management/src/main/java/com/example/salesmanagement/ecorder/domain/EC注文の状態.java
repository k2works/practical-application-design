package com.example.salesmanagement.ecorder.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * EC 注文の状態（引当・出荷の軸）。保留（対応表に無い商品がある）→ 取込済。キャンセルは、どの状態からもでき、終わりの状態。
 * 引当済以降は IT28 で足す。顧客の結び（統合・解除）は、この状態には含めない。結びは名寄せの履歴から導く。
 * 状態の履歴に昔の「顧客確定」の行があっても、状態としては読み飛ばす（IT27 までの名残。結びは名寄せの履歴が正）。
 */
@ValueObject
public enum EC注文の状態 {
    保留, 取込済, キャンセル;

    /** この状態から、先の状態に進められるか。 */
    public boolean 進められる(EC注文の状態 先) {
        return switch (this) {
            case 保留 -> 先 == 取込済 || 先 == キャンセル;
            case 取込済 -> 先 == キャンセル;
            case キャンセル -> false;
        };
    }
}
