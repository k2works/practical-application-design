package com.example.salesmanagement.retail.presentation;

import com.example.salesmanagement.retail.domain.下書き;
import com.example.salesmanagement.retail.domain.会計の付帯;
import com.example.salesmanagement.retail.domain.支払手段;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 確定で受け取る内容。
 */
public record 確定の要求(UUID requestId, List<下書きの要求.行> lines, String customerNumber, String paymentMethod) {

    public 確定の要求 {
        lines = lines == null ? List.of() : List.copyOf(lines);
        if (requestId == null) {
            throw new 業務ルール違反("確定要求 ID がありません");
        }
    }

    public 下書き 下書き() {
        return new 下書きの要求(lines).下書き();
    }

    public 会計の付帯 付帯() {
        return new 会計の付帯(顧客(), 支払手段());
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
