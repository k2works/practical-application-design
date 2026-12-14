package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.下書きの評価;
import com.example.salesmanagement.retail.domain.販売の金額;
import com.example.salesmanagement.retail.domain.販売明細;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * 下書きの評価の応答。画面は、この値を表示するだけにする。
 */
public record 下書きの応答(
        List<明細> lines, long subtotal, long tax, long totalIncludingTax, boolean confirmable, List<String> reasons) {

    public 下書きの応答 {
        lines = List.copyOf(lines);
        reasons = List.copyOf(reasons);
    }

    public static 下書きの応答 から(下書きの評価 評価) {
        販売の金額 金額 = 評価.明細().金額();
        return new 下書きの応答(
                StreamSupport.stream(評価.明細().spliterator(), false).map(下書きの応答::明細).toList(),
                金額.本体().円(),
                金額.消費税().円(),
                金額.税込().円(),
                評価.確定できる(),
                評価.理由().理由());
    }

    private static 明細 明細(販売明細 一件) {
        return new 明細(
                一件.品().商品コード().値(),
                一件.品().名称(),
                一件.品().販売単位().name(),
                一件.個数(),
                一件.値付け().単価().金額().円(),
                一件.金額().円());
    }

    /** 明細の 1 行。 */
    public record 明細(
            String productCode, String name, String saleUnit, int quantity, long unitPrice, long amount) {
    }
}
