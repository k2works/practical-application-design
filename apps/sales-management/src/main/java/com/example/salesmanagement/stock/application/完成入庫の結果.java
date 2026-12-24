package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.stock.domain.在庫ロット;
import com.example.salesmanagement.stock.domain.完成入庫;
import com.example.salesmanagement.stock.domain.製造使用の明細;
import java.util.List;

/**
 * 完成入庫を記録した結果。作った製品ロットと、使った原料のロット。
 */
public record 完成入庫の結果(完成入庫 完成入庫, 在庫ロット 在庫ロット, List<製造使用の明細> 使った原料) {

    public 完成入庫の結果 {
        使った原料 = List.copyOf(使った原料);
    }
}
