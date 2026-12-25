package com.example.productionmanagement.architecture.sample.onion.master.domain;

import com.example.productionmanagement.architecture.sample.onion.master.datasource.製品データソース;

/** ドメインの輪から、外側の輪を参照する違反。 */
public record 製品(製品データソース 保存先) {
}
