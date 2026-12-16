package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.提案した商品;
import com.example.salesmanagement.proposal.domain.提案リポジトリ;
import com.example.salesmanagement.shared.提案の記録の一覧;
import com.example.salesmanagement.shared.提案の記録の表示;
import com.example.salesmanagement.shared.提案履歴の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 顧客の詳細へ、提案履歴を渡す。共有の窓口を提案のコンテキストで満たす。 */
@Component
public class 提案履歴の提供 implements 提案履歴の照会 {

    private static final String 区切り = "、";

    private final 提案リポジトリ 提案一覧;

    public 提案履歴の提供(提案リポジトリ 提案一覧) {
        this.提案一覧 = 提案一覧;
    }

    @Override
    @Transactional(readOnly = true)
    public 提案の記録の一覧 照会する(顧客番号 顧客番号, int 件数) {
        return new 提案の記録の一覧(提案一覧.顧客の提案(顧客番号, 件数).stream()
                .map(概要 -> new 提案の記録の表示(
                        概要.番号().値(),
                        概要.提案日時().toLocalDate(),
                        概要.商品().商品().stream().map(提案した商品::名称).collect(Collectors.joining(区切り)),
                        概要.調理法().orElse(""),
                        概要.現在の反応().反応().name()))
                .toList());
    }
}
