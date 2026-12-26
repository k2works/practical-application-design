package com.example.salesmanagement.ecorder.application;

import java.util.Optional;

/** 画面に出す注文の 1 行。EC の商品コードに、対応表で結んだ自社の商品名を添える（対応が無ければコードだけ）。 */
public record 明細の表示(String EC商品コード, Optional<String> 商品名, int 数量, long 金額) {
}
