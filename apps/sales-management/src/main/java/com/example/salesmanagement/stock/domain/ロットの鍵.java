package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.商品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ロットの鍵。ロット番号は商品ごとに一意なので、商品コードとの組でロットを指す。
 */
@ValueObject
public record ロットの鍵(商品コード 商品, ロット番号 ロット) {

    /** 画面とメッセージに出す名前（ロット番号と商品コード）。 */
    public String 表示() {
        return ロット.値() + "（" + 商品.値() + "）";
    }
}
