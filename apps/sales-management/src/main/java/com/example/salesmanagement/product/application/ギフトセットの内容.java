package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.商品名;
import com.example.salesmanagement.product.domain.構成明細の一覧;
import com.example.salesmanagement.product.domain.税の扱い;
import com.example.salesmanagement.product.domain.規格と原価;

/**
 * 登録するギフトセットの内容。温度帯は構成から決まるので、持たない。
 */
public record ギフトセットの内容(商品名 名称, 税の扱い 税, 単価 店頭の単価, 規格と原価 規格, 構成明細の一覧 構成) {
}
