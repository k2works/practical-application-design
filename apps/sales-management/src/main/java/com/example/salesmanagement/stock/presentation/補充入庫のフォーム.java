package com.example.salesmanagement.stock.presentation;

import java.util.List;

/**
 * 補充入庫画面の入力。画面に戻すときに入力を残すため、すべて文字列のまま持つ。原料は、商品と数量を同じ順に並べる。
 */
public record 補充入庫のフォーム(
        String product, String quantity, String expiry, String lotNumber, String location,
        List<String> materialProduct, List<String> materialQuantity) {

    /** 画面に出す原料の行の数。 */
    public static final int 原料の行数 = 3;

    public 補充入庫のフォーム {
        materialProduct = materialProduct == null ? List.of() : List.copyOf(materialProduct);
        materialQuantity = materialQuantity == null ? List.of() : List.copyOf(materialQuantity);
    }

    public static 補充入庫のフォーム 空() {
        return new 補充入庫のフォーム("", "", "", "", "", List.of(), List.of());
    }

    /** 画面の行（0 から）に出す原料の商品。入っていなければ空。 */
    public String 原料の商品(int 行) {
        return 行 < materialProduct.size() ? materialProduct.get(行) : "";
    }

    /** 画面の行（0 から）に出す原料の数量。入っていなければ空。 */
    public String 原料の数量(int 行) {
        return 行 < materialQuantity.size() ? materialQuantity.get(行) : "";
    }
}
