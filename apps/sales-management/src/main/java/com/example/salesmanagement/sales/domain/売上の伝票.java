package com.example.salesmanagement.sales.domain;

import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;

/**
 * 売上の見出し。元伝票番号は、売上の元になった店頭販売などの番号。
 */
public record 売上の伝票(販路 販路, LocalDate 計上日, String 元伝票番号, String 担当者コード) {
}
