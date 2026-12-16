package com.example.salesmanagement.retail.presentation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 後入力の画面から送られる値。空の欄は、値がないものとして受ける。
 * 明細は、商品を選んだ行だけを後入力の要求にする。
 */
public record 後入力の入力(
        UUID requestId,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime saleDateTime,
        String receiptNumber,
        Long paperTotal,
        Boolean acknowledgeDuplicate,
        String customerNumber,
        List<行> lines) {

    /** 控えの 1 行。 */
    public record 行(String productCode, Integer quantity, Long paperAmount) {

        boolean 選んである() {
            return productCode != null && !productCode.isBlank();
        }
    }

    public 後入力の入力 {
        lines = lines == null ? List.of() : List.copyOf(lines);
    }

    public 後入力の要求 要求にする() {
        return new 後入力の要求(
                requestId,
                saleDateTime,
                receiptNumber,
                paperTotal,
                Boolean.TRUE.equals(acknowledgeDuplicate),
                lines.stream().filter(行::選んである)
                        .map(行 -> new 後入力の要求.行(
                                行.productCode(),
                                行.quantity() == null ? 0 : 行.quantity(),
                                行.paperAmount() == null ? 0 : 行.paperAmount()))
                        .toList(),
                customerNumber,
                null);
    }
}
