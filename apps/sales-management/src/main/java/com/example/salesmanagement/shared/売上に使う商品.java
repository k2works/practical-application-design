package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 売上を起こすために、商品が答える情報：名称・販売単位と、税・円未満の丸め方（ADR-015。商品の集約の中身は渡さない）。 */
@ValueObject
public record 売上に使う商品(String 名称, 販売単位 販売単位, 税区分 税区分, 税率区分 税率区分, 円未満の丸め方 丸め方) {
}
