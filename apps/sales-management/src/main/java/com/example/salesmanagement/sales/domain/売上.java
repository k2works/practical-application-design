package com.example.salesmanagement.sales.domain;

/**
 * 売上（集約ルート・コト）。
 */
public record 売上(売上の伝票 伝票, 売上明細の集まり 明細) {
}
