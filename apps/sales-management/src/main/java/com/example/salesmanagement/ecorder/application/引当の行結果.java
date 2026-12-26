package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文番号;

/** 一括引当の 1 件の結果。結果は、引当済・引当待ち・「対象外：理由」。 */
public record 引当の行結果(EC注文番号 番号, String 結果) {
}
