package com.example.salesmanagement.product.application;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.product.domain.商品;
import com.example.salesmanagement.product.domain.商品の内容;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.販売条件の履歴;
import com.example.salesmanagement.product.domain.販路別販売条件;
import com.example.salesmanagement.shared.annotation.livingdocument.MustSee;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.販路;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品を登録する。
 */
@MustSee(topic = MustSee.題材.監査, description = "業務の操作を残す手本。対象と、後から読んで分かる備考を渡す。")
@Service
public class 商品の登録 {

    private final 商品リポジトリ 商品一覧;
    private final Clock 時計;
    private static final String 画面からの登録 = "";

    private final 監査の記録 監査;

    public 商品の登録(商品リポジトリ 商品一覧, Clock 時計, 監査の記録 監査) {
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    /** この画面や一括登録で、単品の商品として登録できないときの理由。登録できるなら空。 */
    public Optional<String> 登録できない理由(商品の内容 内容) {
        return 内容.扱い().区分().単品で登録できない理由();
    }

    /** 店頭の単価は、登録した日から適用する（US-02 の最小限）。 */
    @Transactional
    public 商品 登録する(商品の内容 内容, 単価 店頭の単価) {
        return 登録する(内容, 店頭の単価, 画面からの登録);
    }

    /** 一括登録の 1 行として登録する。監査の備考で、画面からの登録と見分けられるように行番号を残す（US-06）。 */
    @Transactional
    public 商品 CSVの行として登録する(商品の内容 内容, 単価 店頭の単価, int 行番号) {
        return 登録する(内容, 店頭の単価, "CSV 一括登録 " + 行番号 + " 行目");
    }

    private 商品 登録する(商品の内容 内容, 単価 店頭の単価, String 登録の経路) {
        登録できない理由(内容).ifPresent(理由 -> {
            throw new 業務ルール違反(理由);
        });
        販路別販売条件 条件 = new 販路別販売条件(販路.直営小売, 店頭の単価, LocalDate.now(時計));
        商品 商品 = new 商品(商品一覧.商品コードを採番する(), 内容, new 販売条件の履歴(条件));
        商品一覧.登録する(商品);
        監査.記録する(監査操作.登録, new 記録の対象("商品マスタ", 商品.商品コード().値()),
                備考(登録の経路, 内容, 店頭の単価));
        return 商品;
    }

    /** 備考は「経路、商品名: …、店頭の単価: … 円」。画面からの登録は経路を付けない。 */
    private static String 備考(String 登録の経路, 商品の内容 内容, 単価 店頭の単価) {
        String 経路の前置き = 登録の経路.isEmpty() ? "" : 登録の経路 + "、";
        return 経路の前置き + "商品名: " + 内容.名称().名称() + "、店頭の単価: " + 店頭の単価.金額().円() + " 円";
    }
}
