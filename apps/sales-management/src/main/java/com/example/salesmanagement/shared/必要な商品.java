package com.example.salesmanagement.shared;

import org.jmolecules.ddd.annotation.ValueObject;

/** 引き当てるために必要な商品と数量（EC 注文の 1 行分）。ギフトセットは、在庫の側で構成商品に展開する。 */
@ValueObject
public record 必要な商品(商品コード 商品, int 数量) {
}
