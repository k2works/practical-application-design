package com.example.salesmanagement.stock.domain;

import java.time.LocalDate;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * ロットのいまの様子（期限と、履歴から導いた残数）。ほかのコンテキスト（商品開発など）が、ロットを名指しで読むための形。在庫照会リポジトリから返る。
 */
@ValueObject
public record ロットの現況(LocalDate 期限, int 残数) {
}
