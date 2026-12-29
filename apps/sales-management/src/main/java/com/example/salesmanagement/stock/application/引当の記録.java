package com.example.salesmanagement.stock.application;

import com.example.salesmanagement.product.domain.入荷できる商品;
import com.example.salesmanagement.product.domain.商品リポジトリ;
import com.example.salesmanagement.product.domain.構成明細;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.在庫不足;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.stock.domain.先入先出の規則;
import com.example.salesmanagement.stock.domain.再送防止の識別子;
import com.example.salesmanagement.stock.domain.呼び出し元;
import com.example.salesmanagement.stock.domain.引当;
import com.example.salesmanagement.stock.domain.引当リポジトリ;
import com.example.salesmanagement.stock.domain.引当ポリシー;
import com.example.salesmanagement.stock.domain.引当の計画;
import com.example.salesmanagement.stock.domain.引当候補の一覧;
import com.example.salesmanagement.stock.domain.引当番号;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 引当・出庫・取消。1 つの取引で、引当と履歴を追記し、監査に残す。ギフトセットは構成商品ごとに引き当てる。
 * 引当番号を先に取ってから候補を読む。採番の行ロックが、同じ取引の引当を直列にする（ADR-019）。
 */
@Service
public class 引当の記録 {

    private static final String 商品がない = "商品がありません";

    private final 引当リポジトリ 引当一覧;
    private final 商品リポジトリ 商品一覧;
    private final Clock 時計;
    private final 監査の記録 監査;

    public 引当の記録(引当リポジトリ 引当一覧, 商品リポジトリ 商品一覧, Clock 時計, 監査の記録 監査) {
        this.引当一覧 = 引当一覧;
        this.商品一覧 = 商品一覧;
        this.時計 = 時計;
        this.監査 = 監査;
    }

    /** 書き込まずに、候補と割り当てと不足数量を返す。 */
    @Transactional(readOnly = true)
    public 引当の見込み 見込む(商品コード 商品コード, int 数量) {
        return 見込みを求める(商品コード, 数量);
    }

    private 引当の見込み 見込みを求める(商品コード 商品コード, int 数量) {
        入荷できる商品 商品 = 商品を確かめる(商品コード);
        引当候補の一覧 候補 = 候補(商品コード);
        return new 引当の見込み(商品.名称(), 候補, 引当ポリシー.引き当てる(候補, 数量));
    }

    /** 単品は 1 つ、ギフトセットは構成商品ごとの見込み。数量は、ギフトセットではセット数。 */
    @Transactional(readOnly = true)
    public 見込みの一覧 見込みを作る(商品コード 商品コード, int 数量) {
        商品一覧.商品コードで探す(商品コード).orElseThrow(() -> new 業務ルール違反(商品がない));
        var 構成 = 商品一覧.今の構成を探す(商品コード);
        if (構成.isEmpty()) {
            return new 見込みの一覧(List.of(見込みを求める(商品コード, 数量)));
        }
        if (数量 <= 0) {
            throw new 業務ルール違反("セット数は 1 以上で入力してください");
        }
        return new 見込みの一覧(構成.get().内訳().明細().stream()
                .map(明細 -> 見込みを求める(明細.構成商品コード(), 数量 * 明細.数量())).toList());
    }

    /** 単品は 1 つの引当、ギフトセットは構成商品ごとの引当にする。 */
    @Transactional
    public 引当の結果 引当を求める(引当の依頼 依頼) {
        商品一覧.商品コードで探す(依頼.商品コード()).orElseThrow(() -> new 業務ルール違反(商品がない));
        if (商品一覧.今の構成を探す(依頼.商品コード()).isPresent()) {
            return ギフトを引き当てる(依頼.商品コード(), 依頼.数量(), 依頼.呼び出し元(), 依頼.識別子());
        }
        return new 引当の結果(List.of(単品を引き当てる(依頼)));
    }

    @Transactional
    public 引当 引き当てる(引当の依頼 依頼) {
        return 単品を引き当てる(依頼);
    }

    private 引当 単品を引き当てる(引当の依頼 依頼) {
        入荷できる商品 商品 = 商品を確かめる(依頼.商品コード());
        return 引き当てて記録する(商品, 依頼.数量(), 依頼.呼び出し元(), 依頼.識別子());
    }

    /** セット数 × 構成の数量を、構成商品ごとに引き当てる。1 つでも不足なら、全体を確定しない。 */
    @Transactional
    public 引当の結果 ギフトセットを引き当てる(商品コード ギフト商品コード, int セット数, 呼び出し元 呼び出し元) {
        return ギフトを引き当てる(ギフト商品コード, セット数, 呼び出し元, 再送防止の識別子.なし());
    }

    private 引当の結果 ギフトを引き当てる(
            商品コード ギフト商品コード, int セット数, 呼び出し元 呼び出し元, 再送防止の識別子 識別子) {
        商品一覧.商品コードで探す(ギフト商品コード).orElseThrow(() -> new 業務ルール違反(商品がない));
        var 構成 = 商品一覧.今の構成を探す(ギフト商品コード)
                .orElseThrow(() -> new 業務ルール違反("ギフトセットの構成がありません"));
        if (セット数 <= 0) {
            throw new 業務ルール違反("セット数は 1 以上で入力してください");
        }
        List<引当> 引当 = new ArrayList<>();
        for (構成明細 明細 : 構成.内訳().明細()) {
            入荷できる商品 商品 = 商品を確かめる(明細.構成商品コード());
            引当.add(引き当てて記録する(商品, セット数 * 明細.数量(), 呼び出し元, 識別子));
        }
        return new 引当の結果(引当);
    }

    @Transactional(readOnly = true)
    public 引当 引当を探す(引当番号 番号) {
        return 探す(番号);
    }

    @Transactional
    public 引当 出庫する(引当番号 番号) {
        引当 出庫済 = 探す(番号).出庫する();
        引当一覧.出庫を記録する(出庫済, LocalDateTime.now(時計));
        監査.記録する(監査操作.更新, 対象(番号), "出庫: " + 出庫済.明細().合計());
        return 出庫済;
    }

    @Transactional
    public 引当 取り消す(引当番号 番号) {
        引当 取消 = 探す(番号).取り消す();
        引当一覧.取消を記録する(取消, LocalDateTime.now(時計));
        監査.記録する(監査操作.取消, 対象(番号), "引当の取消: " + 取消.明細().合計());
        return 取消;
    }

    /**
     * 採番の行ロックを取ったあとで、同じ識別子の引当があれば、新しく作らず、先の引当を返す（ADR-020）。
     * 同時に同じ識別子が届いても、後の依頼は、先の取引が終わるのを待ってから、これを見る。
     */
    private 引当 引き当てて記録する(入荷できる商品 商品, int 数量, 呼び出し元 呼び出し元, 再送防止の識別子 識別子) {
        LocalDate 今日 = LocalDate.now(時計);
        引当番号 番号 = 引当一覧.引当番号を採番する(今日);
        var 記録済み = 引当一覧.識別子で探す(識別子, 商品.商品コード());
        if (記録済み.isPresent()) {
            return 記録済み.get();
        }
        引当の計画 計画 = 引当ポリシー.引き当てる(先入先出の規則.候補を選ぶ(引当一覧.期限内の候補を探す(商品.商品コード(), 今日), 今日), 数量);
        if (!計画.確定できる()) {
            throw new 在庫不足(商品.名称() + "の在庫が足りません。不足は " + 計画.不足数量() + " です");
        }
        引当 確定 = 引当.確定する(番号, 商品.商品コード(), 呼び出し元, 計画);
        引当一覧.記録する(確定, 識別子, LocalDateTime.now(時計));
        監査.記録する(監査操作.登録, 対象(番号), "引当: " + 商品.名称() + "、" + 数量);
        return 確定;
    }

    private 引当候補の一覧 候補(商品コード 商品コード) {
        LocalDate 今日 = LocalDate.now(時計);
        return 先入先出の規則.候補を選ぶ(引当一覧.期限内の候補を探す(商品コード, 今日), 今日);
    }

    private 入荷できる商品 商品を確かめる(商品コード 商品コード) {
        商品一覧.商品コードで探す(商品コード).orElseThrow(() -> new 業務ルール違反(商品がない));
        return 商品一覧.入荷できる商品を探す(商品コード)
                .orElseThrow(() -> new 業務ルール違反("在庫を管理しない商品は引き当てられません"));
    }

    private 引当 探す(引当番号 番号) {
        return 引当一覧.探す(番号).orElseThrow(() -> new 業務ルール違反("引当が見つかりません: " + 番号.値()));
    }

    private static 記録の対象 対象(引当番号 番号) {
        return new 記録の対象("引当データ", 番号.値());
    }
}
