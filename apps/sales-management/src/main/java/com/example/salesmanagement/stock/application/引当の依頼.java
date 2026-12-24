package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import com.example.salesmanagement.stock.domain.呼び出し元;

/**
 * 引当の依頼。どの商品を、いくつ、どの伝票のために引き当てるか。
 * 再送防止の識別子があるときは、同じ識別子の依頼が二重に届いても、引当は 1 件（ADR-020）。
 */
public record 引当の依頼(商品コード 商品コード, int 数量, 呼び出し元 呼び出し元, 再送防止の識別子 識別子) {

    public 引当の依頼(商品コード 商品コード, int 数量, 呼び出し元 呼び出し元) {
        this(商品コード, 数量, 呼び出し元, 再送防止の識別子.なし());
    }
}
