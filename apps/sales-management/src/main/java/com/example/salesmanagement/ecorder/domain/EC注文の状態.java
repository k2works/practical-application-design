package com.example.salesmanagement.ecorder.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * EC 注文の状態。保留（対応表に無い商品がある）→ 取込済 → 顧客確定。顧客確定からは、統合の解除で取込済に戻れる。
 * キャンセルは、どの状態からもでき、終わりの状態。引当済以降は IT28 で足す。
 */
@ValueObject
public enum EC注文の状態 {
    保留, 取込済, 顧客確定, キャンセル;

    /** この状態から、先の状態に進められるか。 */
    public boolean 進められる(EC注文の状態 先) {
        return switch (this) {
            case 保留 -> 先 == 取込済 || 先 == キャンセル;
            case 取込済 -> 先 == 顧客確定 || 先 == キャンセル;
            case 顧客確定 -> 先 == 取込済 || 先 == キャンセル;
            case キャンセル -> false;
        };
    }
}
