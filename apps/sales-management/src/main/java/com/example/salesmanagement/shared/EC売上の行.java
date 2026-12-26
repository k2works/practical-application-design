package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** EC 注文の売上の 1 行：自社の商品と数量と、EC の金額（行合計）。税込か税抜かは、売上を起こす側が決める（H23）。 */
@ValueObject
public record EC売上の行(商品コード 商品, int 数量, 金額 金額) {
}
