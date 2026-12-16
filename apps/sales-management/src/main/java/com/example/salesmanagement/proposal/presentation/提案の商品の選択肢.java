package com.example.salesmanagement.proposal.presentation;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;

/** 提案の記録画面の、提案する商品の選択肢。今日の店頭で売れる商品から選ぶ。 */
@Component
class 提案の商品の選択肢 {

    private final 商品リポジトリ 商品一覧;
    private final Clock 時計;

    提案の商品の選択肢(商品リポジトリ 商品一覧, Clock 時計) {
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
    }

    List<商品の選択肢> 選択肢() {
        LocalDate 今日 = LocalDate.now(時計);
        return 商品一覧.店頭で販売できる商品を探す("", 今日).店頭の商品(今日)
                .map(商品 -> new 商品の選択肢(商品.商品コード().値(), 商品.名称()))
                .toList();
    }

    /** 商品の選択肢。値は商品コード。 */
    record 商品の選択肢(String code, String label) {
    }
}
