package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.後入力の内容;
import com.example.salesmanagement.retail.domain.後入力の明細;
import com.example.salesmanagement.retail.domain.後入力の行;
import com.example.salesmanagement.retail.domain.支払手段;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 後入力で受け取る内容。紙の金額は、明細ごとの税込の金額。控えの合計は、あれば照合する。
 */
public record 後入力の要求(
        UUID requestId,
        LocalDateTime saleDateTime,
        String receiptNumber,
        Long paperTotal,
        boolean acknowledgeDuplicate,
        List<行> lines,
        String customerNumber,
        String paymentMethod) {

    /** 控えの 1 行。 */
    public record 行(String productCode, int quantity, long paperAmount) {
    }

    public 後入力の要求 {
        lines = lines == null ? List.of() : List.copyOf(lines);
    }

    public 後入力の内容 内容() {
        return new 後入力の内容(
                requestId,
                saleDateTime,
                receiptNumber,
                new 後入力の明細(lines.stream()
                        .map(一件 -> new 後入力の行(new 商品コード(一件.productCode()), 一件.quantity(), new 金額(一件.paperAmount())))
                        .toList()),
                new 会計の付帯(顧客(), 支払手段()),
                acknowledgeDuplicate,
                paperTotal == null ? null : new 金額(paperTotal));
    }

    private 顧客番号 顧客() {
        return customerNumber == null || customerNumber.isBlank() ? null : new 顧客番号(customerNumber);
    }

    private 支払手段 支払手段() {
        if (paymentMethod == null || paymentMethod.isBlank()) {
            return null;
        }
        return Arrays.stream(支払手段.values()).filter(手段 -> 手段.name().equals(paymentMethod)).findFirst()
                .orElseThrow(() -> new 業務ルール違反("支払手段は、現金かキャッシュレスを選んでください"));
    }
}
