package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.stock.domain.引当;
import java.util.List;

/**
 * ギフトセットの引当の結果。構成商品ごとの引当（1 つの取引）。
 */
public record 引当の結果(List<引当> 引当) {

    public 引当の結果 {
        引当 = List.copyOf(引当);
    }
}
