package com.example.salesmanagement.proposal.domain;

import com.example.salesmanagement.shared.商品コード;
import org.jmolecules.ddd.annotation.ValueObject;

/** 履歴に出す、提案した商品。名称は表示のために添える。 */
@ValueObject
public record 提案した商品(商品コード 商品コード, String 名称) {
}
