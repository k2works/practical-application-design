package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.下書きの行;
import com.example.salesmanagement.shared.商品コード;
import java.util.List;

/**
 * 下書きの評価と確定で受け取る明細。
 */
public record 下書きの要求(List<行> lines) {

    public 下書きの要求 {
        lines = lines == null ? List.of() : List.copyOf(lines);
    }

    public 下書き 下書き() {
        return new 下書き(lines.stream()
                .map(一件 -> new 下書きの行(new 商品コード(一件.productCode()), 一件.quantity()))
                .toList());
    }

    /** 明細の 1 行。 */
    public record 行(String productCode, int quantity) {
    }
}
