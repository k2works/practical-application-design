package com.example.salesmanagement.shared;

import java.util.Optional;
import org.jmolecules.ddd.annotation.Service;

/** 売上を起こす側（EC の出荷）へ、商品の名称・税・丸め方を答える窓口。商品がなければ空。 */
@Service
@FunctionalInterface
public interface 売上に使う商品の照会 {

    Optional<売上に使う商品> 商品(商品コード 商品コード);
}
