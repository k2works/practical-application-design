package com.example.salesmanagement.retail.application;

import com.example.salesmanagement.product.domain.商品の一覧;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.商品区分;
import com.example.salesmanagement.retail.domain.店頭販売リポジトリ;
import com.example.salesmanagement.retail.domain.販売回数;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.Arrays;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 店頭で売れる商品を、区分・名称・読みで探し、直近 30 日によく売れた順に並べる（US-04）。
 * 売れる商品かの判断は product の商品が持ち、売れた件数は retail の販売の記録から数える（ADR-015）。
 */
@Service
@Transactional(readOnly = true)
public class 店頭の商品の検索 {

    private static final int 集計の日数 = 30;

    private final 商品リポジトリ 商品一覧;
    private final 店頭販売リポジトリ 販売一覧;

    public 店頭の商品の検索(商品リポジトリ 商品一覧, 店頭販売リポジトリ 販売一覧) {
        this.商品一覧 = 商品一覧;
        this.販売一覧 = 販売一覧;
    }

    /** 区分の名前が空なら、区分では絞らない。「今日」は呼び出し側が 1 回だけ求めて渡す。 */
    public 商品の一覧 探す(String 名称の一部, String 区分の名前, LocalDate 今日) {
        商品の一覧 候補 = 区分の名前.isBlank()
                ? 商品一覧.店頭で販売できる商品を探す(名称の一部, 今日)
                : 商品一覧.店頭で販売できる商品を探す(名称の一部, 区分(区分の名前), 今日);
        販売回数 回数 = 販売一覧.販売回数を数える(今日.minusDays(集計の日数).atStartOfDay());
        return 候補.並べ替える(回数.よく売れる順());
    }

    private static 商品区分 区分(String 名前) {
        return Arrays.stream(商品区分.values())
                .filter(区分 -> 区分.name().equals(名前))
                .findFirst()
                .orElseThrow(() -> new 業務ルール違反("区分を選んでください: " + 名前));
    }
}
