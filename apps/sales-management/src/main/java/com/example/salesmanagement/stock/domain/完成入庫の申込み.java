package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.shared.商品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 完成入庫を受け付けるときの入力の束（引数の数を抑える）。期限は空のとき null。
 */
@ValueObject
public record 完成入庫の申込み(商品コード 商品コード, int 数量, 期限 期限, 原料の使用の一覧 原料) {
}
