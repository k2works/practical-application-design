package com.example.salesmanagement.productplan.application;

import com.example.salesmanagement.productplan.domain.企画の写真リポジトリ;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.productplan.domain.商品企画リポジトリ;
import com.example.salesmanagement.productplan.domain.試作の記録;
import com.example.salesmanagement.productplan.domain.試作の写真;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.金額;
import java.time.Clock;
import java.time.LocalDate;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品企画を起こし、試作を記録し、採用か見送りかを決める（US-27）。企画の行を押さえてから、状態を確かめて追記する。
 * 監査の備考に、個人情報は入れない。
 */
@Service
public class 商品企画の記録 {

    private static final String 対象表 = "商品企画データ";

    private final 商品企画リポジトリ 企画一覧;
    private final Clock 時計;
    private final 監査の記録 監査;
    private final 企画の写真リポジトリ 写真一覧;

    public 商品企画の記録(商品企画リポジトリ 企画一覧, Clock 時計, 監査の記録 監査, 企画の写真リポジトリ 写真一覧) {
        this.企画一覧 = 企画一覧;
        this.時計 = 時計;
        this.監査 = 監査;
        this.写真一覧 = 写真一覧;
    }

    @Transactional
    public 商品企画 起こす(String 名称, String 狙い, String 想定販路) {
        企画番号 番号 = 企画一覧.企画番号を採番する(LocalDate.now(時計));
        商品企画 企画 = 商品企画.起こす(番号, 名称, 狙い, 想定販路);
        企画一覧.起こしを記録する(企画);
        監査.記録する(監査操作.登録, new 記録の対象(対象表, 番号.値()), "商品企画を起こした: " + 企画.名称());
        return 企画;
    }

    @Transactional
    public 商品企画 試作を記録する(String 番号, String メモ, long 原価見込み) {
        試作の記録 記録 = new 試作の記録(メモ, new 金額(原価見込み));
        商品企画 進んだ = 進める(番号, 企画 -> 企画.試作を記録する(記録));
        企画一覧.試作を記録する(進んだ.番号(), 記録);
        監査.記録する(監査操作.登録, new 記録の対象(対象表, 番号), "試作を記録した（原価の見込み " + 原価見込み + " 円）");
        return 進んだ;
    }

    /** 試作を、写真つきで記録する（同じ取引の中で）。写真は、直前の試作に添える。 */
    @Transactional
    public 商品企画 写真つきで試作を記録する(String 番号, 試作の記録 記録, 試作の写真 写真) {
        商品企画 進んだ = 進める(番号, 企画 -> 企画.試作を記録する(記録));
        企画一覧.試作を記録する(進んだ.番号(), 記録);
        写真一覧.写真を残す(進んだ.番号(), 写真);
        監査.記録する(監査操作.登録, new 記録の対象(対象表, 番号),
                "試作を記録した（原価の見込み " + 記録.原価見込み().円() + " 円、写真 " + 写真.大きさ() + " バイト）");
        return 進んだ;
    }

    /** 店舗の評価を残す。店舗の様子を聞いた専務が、メモだけを残す。 */
    @Transactional
    public 商品企画 店舗評価を記録する(String 番号, String メモ) {
        試作の記録 記録 = 試作の記録.店舗評価(メモ);
        商品企画 進んだ = 進める(番号, 企画 -> 企画.試作を記録する(記録));
        企画一覧.試作を記録する(進んだ.番号(), 記録);
        監査.記録する(監査操作.登録, new 記録の対象(対象表, 番号), "店舗の評価を記録した");
        return 進んだ;
    }

    @Transactional
    public 商品企画 採用する(String 番号, String 理由) {
        商品企画 進んだ = 進める(番号, 企画 -> 企画.採用する(理由));
        企画一覧.状態を記録する(進んだ.番号(), 進んだ.状態(), 進んだ.理由());
        監査.記録する(監査操作.更新, new 記録の対象(対象表, 番号), "採用した: " + 進んだ.理由());
        return 進んだ;
    }

    @Transactional
    public 商品企画 見送る(String 番号, String 理由) {
        商品企画 進んだ = 進める(番号, 企画 -> 企画.見送る(理由));
        企画一覧.状態を記録する(進んだ.番号(), 進んだ.状態(), 進んだ.理由());
        監査.記録する(監査操作.更新, new 記録の対象(対象表, 番号), "見送った: " + 進んだ.理由());
        return 進んだ;
    }

    private 商品企画 進める(String 番号, UnaryOperator<商品企画> 操作) {
        企画番号 識別子 = new 企画番号(番号);
        商品企画 今 = 企画一覧.押さえて探す(識別子).orElseThrow(() -> new 業務ルール違反("商品企画 " + 番号 + " がありません"));
        return 操作.apply(今);
    }
}
