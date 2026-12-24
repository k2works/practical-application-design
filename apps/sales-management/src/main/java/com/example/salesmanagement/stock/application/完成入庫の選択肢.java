package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.入荷できる商品の一覧;
import com.example.salesmanagement.stock.domain.ロケーションの一覧;

/**
 * 補充入庫画面で選ばせる、商品（完成品と原料）・保管場所。
 */
public record 完成入庫の選択肢(入荷できる商品の一覧 商品, ロケーションの一覧 保管場所) {
}
