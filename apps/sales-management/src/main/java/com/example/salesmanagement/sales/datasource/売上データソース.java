package com.example.salesmanagement.sales.datasource;

import com.example.salesmanagement.sales.domain.十一位以下の集計;
import com.example.salesmanagement.sales.domain.表の顧客の内訳;
import com.example.salesmanagement.sales.domain.記録の開始日;
import com.example.salesmanagement.sales.domain.売上;
import com.example.salesmanagement.sales.domain.売上の伝票;
import com.example.salesmanagement.sales.domain.商品の最初の売上日;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.sales.domain.売上の実績;
import com.example.salesmanagement.sales.domain.日別の実績;
import com.example.salesmanagement.sales.domain.日別の実績の一覧;
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.sales.domain.売上の実績の一覧;
import com.example.salesmanagement.sales.domain.集計期間;
import com.example.salesmanagement.sales.domain.売上明細;
import com.example.salesmanagement.sales.domain.顧客別の購入実績;
import com.example.salesmanagement.sales.domain.顧客別の購入実績の一覧;
import com.example.salesmanagement.sales.domain.顧客紐づけの実績;
import com.example.salesmanagement.shared.annotation.livingdocument.GuidedTour;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.採番;
import com.example.salesmanagement.shared.操作者の提供;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import com.example.salesmanagement.shared.販路;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

/**
 * 売上のデータソース。追記だけを行う。
 */
@GuidedTour(rank = 90,
        description = "売上番号を取り、売上と明細を追記する。ここで順路は終わり、API が販売番号と金額を画面に返す。")
@Repository
public class 売上データソース implements 売上リポジトリ {

    private final 売上Mapper mapper;
    private final 採番 発番;
    private final 操作者の提供 操作者;

    public 売上データソース(売上Mapper mapper, 採番 発番, 操作者の提供 操作者) {
        this.mapper = mapper;
        this.発番 = 発番;
        this.操作者 = 操作者;
    }

    @Override
    public void 計上する(売上 売上) {
        String 番号 = 発番.発番する("SALES", 売上.伝票().計上日());
        String ログインID = 操作者.ログインID();
        mapper.売上を登録する(見出し(番号, 売上), ログインID);
        for (売上明細 明細 : 売上.明細()) {
            mapper.明細を登録する(明細の行(番号, 明細), ログインID);
        }
    }

    @Override
    public long 合計(販路 販路, 集計期間 期間) {
        return mapper.合計(販路.name(), 期間.開始(), 期間.終了());
    }

    @Override
    public 売上の実績の一覧 実績(販路 販路, 集計期間 期間) {
        return new 売上の実績の一覧(mapper.実績(販路.name(), 期間.開始(), 期間.終了()).stream()
                .map(行 -> new 売上の実績(new 商品コード(行.商品コード()), 行.商品名(), 行.単位(), 行.数量(), 行.金額()))
                .toList());
    }

    @Override
    public 日別の実績の一覧 日別の実績(販路 販路, 集計期間 期間) {
        return new 日別の実績の一覧(mapper.日別の実績(販路.name(), 期間.開始(), 期間.終了()).stream()
                .map(行 -> new 日別の実績(行.売上日(),
                        new 売上の実績(new 商品コード(行.商品コード()), 行.商品名(), 行.単位(), 行.数量(), 行.金額())))
                .toList());
    }

    @Override
    public 顧客紐づけの実績 顧客紐づけ(販路 販路, 集計期間 期間) {
        顧客紐づけの行 行 = mapper.顧客紐づけ(販路.name(), 期間.開始(), 期間.終了());
        return new 顧客紐づけの実績(行.販売件数(), 行.紐づけた販売件数(), 行.金額(), 行.紐づけた金額());
    }

    @Override
    public 顧客別の購入実績の一覧 顧客別の上位(販路 販路, 集計期間 期間) {
        return new 顧客別の購入実績の一覧(
                mapper.顧客別の上位(販路.name(), 期間.開始(), 期間.終了(), 顧客別の購入実績の一覧.上位の件数).stream()
                        .map(行 -> new 顧客別の購入実績(new 顧客番号(行.顧客コード()), 行.購入金額(), 行.購入回数()))
                        .toList());
    }

    @Override
    public 十一位以下の集計 顧客別の十一位以下(販路 販路, 集計期間 期間) {
        十一位以下の行 行 = mapper.顧客別の十一位以下(販路.name(), 期間.開始(), 期間.終了(), 顧客別の購入実績の一覧.上位の件数);
        return new 十一位以下の集計(行.人数(), 行.合計金額(), 行.購入回数());
    }

    @Override
    public 表の顧客の内訳 表の顧客の内訳(販路 販路, 集計期間 期間) {
        表の顧客の内訳の行 行 = mapper.表の顧客の内訳(販路.name(), 期間.開始(), 期間.終了());
        return new 表の顧客の内訳(行.二回以上(), 行.初めて());
    }

    @Override
    public Optional<記録の開始日> 記録の開始日(販路 販路) {
        return Optional.ofNullable(mapper.記録の開始日(販路.name())).map(記録の開始日::new);
    }

    @Override
    public 商品の最初の売上日 最初の売上日(Collection<商品コード> 商品) {
        if (商品.isEmpty()) {
            return new 商品の最初の売上日(Map.of());
        }
        return new 商品の最初の売上日(mapper.最初の売上日の一覧(商品.stream().map(商品コード::値).toList()).stream()
                .collect(Collectors.toMap(行 -> new 商品コード(行.商品コード()), 最初の売上日の行::日)));
    }

    @Override
    public Optional<LocalDate> 最初の売上日(商品コード 商品) {
        return Optional.ofNullable(mapper.最初の売上日(商品.値()));
    }

    @Override
    public long 打ち消す(発生元の伝票 元, LocalDate 計上日, String 担当者コード) {
        String 番号 = 発番.発番する("SALES", 計上日);
        String ログインID = 操作者.ログインID();
        赤伝の指定 指定 = new 赤伝の指定(番号, 元.種別().name(), 元.番号(), 計上日, 担当者コード);
        if (mapper.赤伝を登録する(指定, ログインID) == 0) {
            throw new 業務ルール違反("打ち消す売上がありません");
        }
        mapper.赤伝の明細を登録する(指定, ログインID);
        return mapper.売上のID(番号);
    }

    private static 売上の行 見出し(String 番号, 売上 売上) {
        売上の伝票 伝票 = 売上.伝票();
        return new 売上の行(
                番号,
                伝票.計上日(),
                伝票.販路().name(),
                伝票.発生元().種別().name(),
                伝票.発生元().番号(),
                伝票.担当者コード(),
                伝票.顧客().map(顧客番号::値).orElse(null),
                伝票.顧客().map(顧客番号::枝番).orElse(null),
                売上.明細().金額の合計().円(),
                売上.明細().消費税の合計().円(),
                売上.明細().税込の合計().円());
    }

    private static 売上明細の行 明細の行(String 番号, 売上明細 明細) {
        return new 売上明細の行(
                番号,
                明細.行番号(),
                明細.元の明細ID(),
                明細.品().商品コード().値(),
                明細.品().名称(),
                明細.数量(),
                明細.品().販売単位().単位(),
                明細.品().単価().円(),
                明細.金額().円(),
                明細.税区分().name(),
                明細.消費税率(),
                明細.消費税額().円());
    }
}
