package com.example.salesmanagement.productplan.application;

import com.example.salesmanagement.productplan.domain.企画の紐づけリポジトリ;
import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.productplan.domain.商品企画リポジトリ;
import com.example.salesmanagement.shared.企画の商品登録の窓口;
import com.example.salesmanagement.shared.取扱の指定;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.課税の指定;
import com.example.salesmanagement.shared.値付け;
import com.example.salesmanagement.shared.金額;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 採用した企画を、商品として登録する（US-28）。企画の名称と、試作の原価の見込みを引き継ぎ、状態を「商品登録済」にする。
 * 商品の登録は、窓口を通して product が行う（既存の商品登録と同じ規則）。
 */
@Service
public class 企画の商品登録 {

    private static final String 対象表 = "企画商品データ";

    private final 商品企画リポジトリ 企画一覧;
    private final 企画の紐づけリポジトリ 紐づけ;
    private final 企画の商品登録の窓口 商品の登録;
    private final 監査の記録 監査;

    public 企画の商品登録(商品企画リポジトリ 企画一覧, 企画の紐づけリポジトリ 紐づけ, 企画の商品登録の窓口 商品の登録, 監査の記録 監査) {
        this.企画一覧 = 企画一覧;
        this.紐づけ = 紐づけ;
        this.商品の登録 = 商品の登録;
        this.監査 = 監査;
    }

    @Transactional
    public 商品コード 登録する(String 番号, 取扱の指定 取扱, 課税の指定 課税, 金額 店頭の単価) {
        商品企画 企画 = 採用した企画を押さえる(番号);
        商品コード 商品 = 商品の登録.登録する(企画.名称(), 取扱, 課税, new 値付け(企画.標準原価().orElse(null), 店頭の単価));
        商品に結ぶ(企画, 商品, "企画から商品を登録した: ");
        return 商品;
    }

    /**
     * 構成登録（S-09）で登録したギフトセットを、採用した企画の商品として紐づける。ギフトセットは構成と一緒に登録するので、
     * 企画からは登録せず、登録済みであること、別の企画に紐づいていないことを確かめる。
     */
    @Transactional
    public 商品コード ギフトセットを紐づける(String 番号, String 商品コードの値) {
        商品企画 企画 = 採用した企画を押さえる(番号);
        商品コード 商品 = new 商品コード(商品コードの値);
        if (!商品の登録.ギフトセットである(商品)) {
            throw new 業務ルール違反("ギフトセットではありません（商品コード " + 商品.値() + "）。構成登録で登録したギフトセットを指定してください");
        }
        if (紐づけ.商品の対応の一覧().商品().anyMatch(商品::equals)) {
            throw new 業務ルール違反("このギフトセットは、すでに別の企画に紐づいています（商品コード " + 商品.値() + "）");
        }
        商品に結ぶ(企画, 商品, "企画にギフトセットを紐づけた: ");
        return 商品;
    }

    private 商品企画 採用した企画を押さえる(String 番号) {
        商品企画 企画 = 企画一覧.押さえて探す(new 企画番号(番号)).orElseThrow(() -> new 業務ルール違反("商品企画 " + 番号 + " がありません"));
        if (企画.状態() != 企画の状態.採用) {
            throw new 業務ルール違反("商品にできるのは、採用した企画だけです（いまは「" + 企画.状態() + "」）");
        }
        return 企画;
    }

    private void 商品に結ぶ(商品企画 企画, 商品コード 商品, String 監査の備考) {
        商品企画 登録済み = 企画.商品登録済にする();
        企画一覧.状態を記録する(企画.番号(), 登録済み.状態(), null);
        紐づけ.商品を対応づける(企画.番号(), 商品);
        監査.記録する(監査操作.登録, new 記録の対象(対象表, 企画.番号().値()), 監査の備考 + 商品.値());
    }
}
