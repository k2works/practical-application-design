package com.example.salesmanagement.productplan.application;

import com.example.salesmanagement.productplan.domain.企画の状態;
import com.example.salesmanagement.productplan.domain.企画の商品の対応;
import com.example.salesmanagement.productplan.domain.企画番号;
import com.example.salesmanagement.productplan.domain.企画の写真リポジトリ;
import com.example.salesmanagement.productplan.domain.企画の紐づけリポジトリ;
import com.example.salesmanagement.productplan.domain.商品企画;
import com.example.salesmanagement.productplan.domain.商品企画の一覧;
import com.example.salesmanagement.productplan.domain.商品企画リポジトリ;
import com.example.salesmanagement.productplan.domain.写真のある試作の一覧;
import com.example.salesmanagement.productplan.domain.試作の写真;
import com.example.salesmanagement.productplan.domain.紐づいたロットの一覧;
import com.example.salesmanagement.sales.domain.商品の最初の売上日;
import com.example.salesmanagement.sales.domain.売上リポジトリ;
import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品企画の一覧と詳細（US-27）。読むだけ。
 */
@Service
public class 商品企画の照会 {

    private final 商品企画リポジトリ 企画一覧;
    private final 企画の紐づけリポジトリ 紐づけ;
    private final 企画の写真リポジトリ 写真一覧;
    private final 売上リポジトリ 売上;

    public 商品企画の照会(商品企画リポジトリ 企画一覧, 企画の紐づけリポジトリ 紐づけ, 企画の写真リポジトリ 写真一覧,
            売上リポジトリ 売上) {
        this.企画一覧 = 企画一覧;
        this.紐づけ = 紐づけ;
        this.写真一覧 = 写真一覧;
        this.売上 = 売上;
    }

    /** 試作の連番（1 から）の写真。 */
    @Transactional(readOnly = true)
    public Optional<試作の写真> 写真(String 番号, int 試作の連番) {
        return 写真一覧.写真を探す(new 企画番号(番号), 試作の連番);
    }

    /** 写真のある試作の連番。 */
    @Transactional(readOnly = true)
    public 写真のある試作の一覧 写真のある試作(String 番号) {
        return 写真一覧.写真のある試作(new 企画番号(番号));
    }

    /** 企画から登録した商品の商品コード。まだ登録していなければ空。 */
    @Transactional(readOnly = true)
    public Optional<商品コード> 商品(String 番号) {
        return 紐づけ.対応する商品(new 企画番号(番号));
    }

    /** 企画に紐づいたロット（残数と期限は、いまの値）。 */
    @Transactional(readOnly = true)
    public 紐づいたロットの一覧 ロット(String 番号) {
        return 紐づけ.紐づいたロット(new 企画番号(番号));
    }

    /** 企画の状態は、売れ始めたかを足して導く。商品登録済で、その商品に売上があれば「販売中」（書き込まない）。 */
    @Transactional(readOnly = true)
    public 商品企画の一覧 一覧() {
        商品企画の一覧 元 = 企画一覧.一覧();
        企画の商品の対応 商品 = 紐づけ.商品の対応の一覧();
        商品の最初の売上日 最初 = 売上.最初の売上日(商品.商品().toList());
        return new 商品企画の一覧(元.企画().stream().map(企画 -> 売れ始めを反映する(企画, 商品, 最初)).toList());
    }

    @Transactional(readOnly = true)
    public Optional<商品企画> 探す(String 番号) {
        return 企画一覧.探す(new 企画番号(番号)).map(this::売れ始めを反映する);
    }

    /** 商品の最初の売上日。商品登録済か販売中のときだけ引く。売れていなければ空。 */
    @Transactional(readOnly = true)
    public Optional<LocalDate> 販売開始日(String 番号) {
        return 最初の売上日(番号);
    }

    private Optional<LocalDate> 最初の売上日(String 番号) {
        return 紐づけ.対応する商品(new 企画番号(番号)).flatMap(売上::最初の売上日);
    }

    private 商品企画 売れ始めを反映する(商品企画 企画) {
        if (企画.状態() != 企画の状態.商品登録済) {
            return 企画;
        }
        return 最初の売上日(企画.番号().値()).isPresent() ? 企画.販売中にする() : 企画;
    }

    private static 商品企画 売れ始めを反映する(商品企画 企画, 企画の商品の対応 商品, 商品の最初の売上日 最初) {
        boolean 売れた = 商品.商品(企画.番号()).flatMap(最初::商品).isPresent();
        return 売れた ? 反映する(企画) : 企画;
    }

    /** 商品登録済の企画だけを「販売中」にする。それ以外の状態は、そのまま。 */
    private static 商品企画 反映する(商品企画 企画) {
        return 企画.状態() == 企画の状態.商品登録済 ? 企画.販売中にする() : 企画;
    }
}
