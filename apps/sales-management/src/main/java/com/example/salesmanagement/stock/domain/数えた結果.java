package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 数えた結果。ロットごとに、画面で見た帳簿数と、数えた実数、差異の理由と備考、廃棄にするか。
 * 実数が空（null）のまま確定はできない。廃棄にするときは、実数を使わない。
 */
@ValueObject
public record 数えた結果(ロットの鍵 ロット, int 見た帳簿数, Integer 実数, 差異理由 理由, String 備考, boolean 廃棄) {
}
