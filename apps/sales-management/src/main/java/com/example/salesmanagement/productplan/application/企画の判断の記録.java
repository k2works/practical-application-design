package com.example.salesmanagement.productplan.application;

import com.example.salesmanagement.productplan.domain.企画の判断;
import com.example.salesmanagement.productplan.domain.企画の判断の一覧;
import com.example.salesmanagement.productplan.domain.企画の判断リポジトリ;
import com.example.salesmanagement.productplan.domain.企画の紐づけリポジトリ;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.判断の区分;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品にした企画の、継続・改良・終了の判断を残す（US-29）。企画の状態は変えない。
 * 判断を残せるのは、商品にした企画だけ。理由は必須で、個人情報は入れない。
 */
@Service
public class 企画の判断の記録 {

    private static final String 対象表 = "企画判断データ";

    private final 企画の紐づけリポジトリ 紐づけ;
    private final 企画の判断リポジトリ 判断一覧;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 企画の判断の記録(企画の紐づけリポジトリ 紐づけ, 企画の判断リポジトリ 判断一覧, 監査の記録 監査, Clock 時計) {
        this.紐づけ = 紐づけ;
        this.判断一覧 = 判断一覧;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    @Transactional
    public void 記録する(String 番号, String 区分, String 理由) {
        企画番号 識別子 = new 企画番号(番号);
        if (紐づけ.対応する商品(識別子).isEmpty()) {
            throw new 業務ルール違反("判断を残せるのは、商品にした企画だけです");
        }
        企画の判断 判断 = new 企画の判断(判断の区分.名称から(区分), 理由, LocalDateTime.now(時計));
        判断一覧.記録する(識別子, 判断);
        監査.記録する(監査操作.登録, new 記録の対象(対象表, 番号), "販売反応の判断を残した: " + 判断.区分());
    }

    /** 新しい順の履歴。 */
    @Transactional(readOnly = true)
    public 企画の判断の一覧 履歴(String 番号) {
        return 判断一覧.履歴(new 企画番号(番号));
    }
}
