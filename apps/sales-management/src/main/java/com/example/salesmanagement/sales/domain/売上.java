package com.example.salesmanagement.sales.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * 売上（集約ルート・コト）。
 */
@AggregateRoot
public record 売上(@Identity 売上の伝票 伝票, 売上明細の集まり 明細) {
}
