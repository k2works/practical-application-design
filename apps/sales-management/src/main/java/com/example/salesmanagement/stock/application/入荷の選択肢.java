package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.入荷できる商品の一覧;
import com.example.salesmanagement.shared.仕入先の一覧;
import com.example.salesmanagement.stock.domain.ロケーションの一覧;

/**
 * 入荷画面で選ばせる、商品・仕入先・保管場所。
 */
public record 入荷の選択肢(入荷できる商品の一覧 商品, 仕入先の一覧 仕入先, ロケーションの一覧 保管場所) {
}
