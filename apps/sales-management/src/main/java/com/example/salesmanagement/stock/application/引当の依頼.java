package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.stock.domain.呼び出し元;

/**
 * 引当の依頼。どの商品を、いくつ、どの伝票のために引き当てるか。
 */
public record 引当の依頼(商品コード 商品コード, int 数量, 呼び出し元 呼び出し元) {
}
