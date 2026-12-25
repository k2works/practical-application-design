package com.example.salesmanagement.productplan.application;

import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.productplan.domain.企画の紐づけリポジトリ;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.productplan.domain.商品企画リポジトリ;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.stock.domain.ロットの鍵;
import com.example.salesmanagement.stock.domain.ロット番号;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 在庫のロットを、商品企画に紐づける（US-27、E4）。企画を押さえてから、確かめて追記する。外す操作は無い。
 */
@Service
public class 企画のロットの紐づけ {

    private final 商品企画リポジトリ 企画一覧;
    private final 企画の紐づけリポジトリ 紐づけ;
    private final 監査の記録 監査;

    public 企画のロットの紐づけ(商品企画リポジトリ 企画一覧, 企画の紐づけリポジトリ 紐づけ, 監査の記録 監査) {
        this.企画一覧 = 企画一覧;
        this.紐づけ = 紐づけ;
        this.監査 = 監査;
    }

    @Transactional
    public void 紐づける(String 番号, String 商品, String ロット番号) {
        ロットの鍵 ロット = new ロットの鍵(new 商品コード(商品), new ロット番号(ロット番号));
        企画番号 識別子 = new 企画番号(番号);
        商品企画 企画 = 企画一覧.押さえて探す(識別子).orElseThrow(() -> new 業務ルール違反("商品企画 " + 番号 + " がありません"));
        if (企画.状態() == 企画の状態.見送り) {
            throw new 業務ルール違反("見送った企画には、ロットを紐づけられません");
        }
        if (!紐づけ.ロットがある(ロット)) {
            throw new 業務ルール違反("ロット " + ロット.表示() + " がありません");
        }
        if (紐づけ.紐づけ済み(識別子, ロット)) {
            throw new 業務ルール違反("ロット " + ロット.表示() + " は、すでに紐づいています");
        }
        紐づけ.ロットを紐づける(識別子, ロット);
        監査.記録する(監査操作.登録, new 記録の対象("企画ロット紐づけデータ", 番号), "ロットを紐づけた: " + ロット.表示());
    }
}
