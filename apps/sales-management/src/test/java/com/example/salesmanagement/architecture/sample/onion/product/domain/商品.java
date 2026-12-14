package com.example.salesmanagement.architecture.sample.onion.product.domain;

import com.example.salesmanagement.architecture.sample.onion.product.datasource.商品データソース;

/** ドメインの輪から、外側の輪を参照する違反。 */
public record 商品(商品データソース 保存先) {
}
