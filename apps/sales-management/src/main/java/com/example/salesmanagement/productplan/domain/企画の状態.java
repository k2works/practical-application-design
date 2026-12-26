package com.example.salesmanagement.productplan.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 企画の状態。企画中 → 試作評価 → 採用 → 商品登録済 → 販売中。商品にする前（企画中・試作評価・採用）なら、見送りにもできる。
 * 商品にしたあとは見送れない（商品と販売の記録があるため）。見送りと販売中は、終わりの状態。
 */
@ValueObject
public enum 企画の状態 {
    企画中, 試作評価, 採用, 見送り, 商品登録済, 販売中;

    /** この状態から、先の状態に進められるか。試作評価は、試作を重ねるので自分にも戻る。 */
    public boolean 進められる(企画の状態 先) {
        return switch (this) {
            case 企画中 -> 先 == 試作評価 || 先 == 見送り;
            case 試作評価 -> 先 == 試作評価 || 先 == 採用 || 先 == 見送り;
            case 採用 -> 先 == 商品登録済 || 先 == 見送り;
            case 商品登録済 -> 先 == 販売中;
            case 見送り, 販売中 -> false;
        };
    }
}
