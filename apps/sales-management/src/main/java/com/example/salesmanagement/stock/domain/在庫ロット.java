package com.example.salesmanagement.stock.domain;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 在庫ロット（集約ルート）。入荷を受領したときに作る。
 * 数量・状態は、入出庫履歴から導く（ここは入庫した数量だけを持つ）。引当・出庫は IT24 以降。
 */
@AggregateRoot
public record 在庫ロット(
        @Identity ロット番号 ロット番号, 商品コード 商品コード, 在庫区分 在庫区分,
        温度帯 温度帯, 保管場所 保管場所, 期限 期限, int 入庫数量) {
}
