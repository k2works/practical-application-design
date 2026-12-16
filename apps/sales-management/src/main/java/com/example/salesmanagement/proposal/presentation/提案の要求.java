package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.proposal.application.提案の依頼;
import com.example.salesmanagement.proposal.domain.反応;
import com.example.salesmanagement.proposal.domain.反応の記録;
import com.example.salesmanagement.proposal.domain.提案の内容;
import com.example.salesmanagement.proposal.domain.提案商品の一覧;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.UUID;

/** 提案を記録する要求。調理法・メモ・販売番号は、なければ空。反応は、省くと未確認。 */
public record 提案の要求(
        UUID requestId,
        String customerNumber,
        List<String> productCodes,
        String cookingMethod,
        String reaction,
        String memo,
        String saleNumber) {

    public 提案の要求 {
        productCodes = productCodes == null ? List.of() : List.copyOf(productCodes);
    }

    public 提案の依頼 依頼() {
        if (requestId == null) {
            throw new 業務ルール違反("記録要求 ID がありません");
        }
        return new 提案の依頼(
                requestId,
                new 顧客番号(customerNumber),
                new 提案の内容(
                        new 提案商品の一覧(productCodes.stream().map(商品コード::new).toList()),
                        cookingMethod,
                        saleNumber),
                new 反応の記録(reaction == null || reaction.isBlank() ? 反応.未確認 : 反応.名称から(reaction), memo));
    }
}
