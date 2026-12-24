package com.example.salesmanagement.stock.domain;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * 引当候補。引き当てられるロットの、期限と残数。
 */
@ValueObject
public record 引当候補(ロット番号 ロット, 期限 期限, 残数 残数) {
}
