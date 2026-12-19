package com.example.salesmanagement.retail.domain;

import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.店頭の商品;
import com.example.salesmanagement.shared.annotation.livingdocument.GuidedTour;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Service;

/**
 * 下書きから、その日の単価と税率で販売の明細を組み立てる。
 */
@GuidedTour(rank = 50,
        description = "下書きの商品と個数から、その日の単価と税率で明細を作る。売れない商品があれば確定できない。")
@Service
public class 販売の組み立て {

    private final 商品リポジトリ 商品一覧;
    private final 消費税率リポジトリ 税率一覧;

    public 販売の組み立て(商品リポジトリ 商品一覧, 消費税率リポジトリ 税率一覧) {
        this.商品一覧 = 商品一覧;
        this.税率一覧 = 税率一覧;
    }

    /** 販売できない商品の行は明細に入れず、理由に残す。 */
    public 下書きの評価 評価する(下書き 下書き, LocalDate 販売日) {
        return 評価する(下書き, 販売日, 販売日);
    }

    /** 後入力：商品はいま売っているものから探し、税率は販売した日のものを使う。 */
    public 下書きの評価 評価する(下書き 下書き, LocalDate 商品を探す日, LocalDate 税率の日) {
        List<販売明細> 明細 = new ArrayList<>();
        List<String> 理由 = new ArrayList<>();
        for (下書きの行 行 : 下書き) {
            明細にする(行, 商品を探す日, 税率の日)
                    .ifPresentOrElse(明細::add, () -> 理由.add(販売できない理由(行)));
        }
        if (下書き.行().isEmpty()) {
            理由.add("商品を加えてください");
        }
        return new 下書きの評価(new 販売明細の集まり(明細), new 確定できない理由(理由));
    }

    private String 販売できない理由(下書きの行 行) {
        return 商品一覧.商品名を探す(行.商品コード())
                .map(名称 -> "「" + 名称 + "」は今日は販売できません。明細から削除してください")
                .orElseGet(() -> "商品コード " + 行.商品コード().値() + " は販売できません");
    }

    private Optional<販売明細> 明細にする(下書きの行 行, LocalDate 商品を探す日, LocalDate 税率の日) {
        return 商品一覧.店頭の商品を探す(行.商品コード(), 商品を探す日)
                .map(商品 -> 明細(商品, 行.個数(), 税率の日));
    }

    private 販売明細 明細(店頭の商品 商品, int 個数, LocalDate 販売日) {
        販売する品 品 = new 販売する品(商品.商品コード(), 商品.名称(), 商品.販売単位(),
                商品一覧.構成の版を探す(商品.商品コード(), 販売日).orElse(null));
        値付け 値 = new 値付け(
                商品.単価(), 商品.税区分(), 税率一覧.税率(商品.税率区分(), 販売日), 商品.丸め方());
        return new 販売明細(品, 値, 個数);
    }
}
