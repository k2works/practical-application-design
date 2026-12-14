package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;

/**
 * 売り上げた品と単価。
 */
public record 売上の品(商品コード 商品コード, String 名称, 販売単位 販売単位, 金額 単価) {
}
