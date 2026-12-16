package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.domain.提案の概要;
import java.time.LocalDateTime;
import java.util.List;

/** 提案履歴の 1 行の応答。現在の反応と、追記の回数を含む。 */
public record 提案の表示(
        String proposalNumber,
        LocalDateTime proposedAt,
        List<商品> products,
        String cookingMethod,
        String saleNumber,
        String reaction,
        String memo,
        int reactionCount) {

    public 提案の表示 {
        products = List.copyOf(products);
    }

    /** 提案した商品。 */
    public record 商品(String code, String name) {
    }

    static 提案の表示 から(提案の概要 概要) {
        return new 提案の表示(
                概要.番号().値(),
                概要.提案日時(),
                概要.商品().商品().stream().map(商品 -> new 商品(商品.商品コード().値(), 商品.名称())).toList(),
                概要.調理法().orElse(null),
                概要.販売番号().orElse(null),
                概要.現在の反応().反応().name(),
                概要.現在の反応().メモの値(),
                概要.反応の回数());
    }
}
