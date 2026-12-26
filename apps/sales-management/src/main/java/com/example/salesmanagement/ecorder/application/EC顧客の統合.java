package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.ecorder.domain.名寄せの行;
import com.example.salesmanagement.ecorder.domain.名寄せリポジトリ;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.顧客の新規登録の窓口;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EC 顧客を既存の顧客に結ぶ（US-37）。候補は人が確定し、自動では統合しない。統合・新規登録・解除は 1 つの取引で、
 * 注文番号の排他で直列にする。確定済みの販売の顧客は変えない（名寄せの行を足すだけ）。
 * 氏名・電話番号・メール・住所は、監査の備考に書かない（顧客番号と注文番号だけ）。
 */
@Service
public class EC顧客の統合 {

    private static final String 対象表 = "EC顧客名寄せデータ";

    private final EC注文リポジトリ 注文一覧;
    private final 名寄せリポジトリ 名寄せ;
    private final 顧客の新規登録の窓口 顧客登録;
    private final 監査の記録 監査;

    public EC顧客の統合(EC注文リポジトリ 注文一覧, 名寄せリポジトリ 名寄せ, 顧客の新規登録の窓口 顧客登録, 監査の記録 監査) {
        this.注文一覧 = 注文一覧;
        this.名寄せ = 名寄せ;
        this.顧客登録 = 顧客登録;
        this.監査 = 監査;
    }

    @Transactional
    public void 統合する(EC注文番号 番号, 顧客番号 顧客) {
        注文一覧.押さえる(番号);
        if (!顧客登録.実在する(顧客)) {
            throw new 業務ルール違反("顧客が見つかりません。顧客番号を確かめてください");
        }
        確定する(注文(番号), 顧客);
    }

    /** 氏名・電話から顧客を登録し、その顧客に統合する。案内可否は EC の同意に従う（なければ不可）。 */
    @Transactional
    public 顧客番号 新規の顧客として登録する(EC注文番号 番号) {
        注文一覧.押さえる(番号);
        EC注文 注文 = 注文(番号);
        EC顧客 注文の顧客 = 注文.内容().顧客();
        String 電話 = 注文の顧客.電話番号().orElseThrow(
                () -> new 業務ルール違反("電話番号が無い注文は、新規の顧客にできません。既存の顧客を選んでください")).値();
        顧客番号 作った = 顧客登録.登録する(注文の顧客.氏名(), 電話, 注文の顧客.案内の同意());
        確定する(注文, 作った);
        return 作った;
    }

    @Transactional
    public void 解除する(EC注文番号 番号) {
        注文一覧.押さえる(番号);
        EC注文 注文 = 注文(番号);
        名寄せの行 行 = 名寄せ.履歴(番号).解除する(番号);
        EC注文 解除後 = 注文.統合を解除する();
        名寄せ.追記する(行);
        注文一覧.状態を記録する(番号, 解除後.状態());
        監査.記録する(監査操作.取消, new 記録の対象(対象表, 番号.値()), "EC 顧客の統合を解除しました（顧客 " + 行.顧客().値() + "）");
    }

    private void 確定する(EC注文 注文, 顧客番号 顧客) {
        名寄せの行 行 = 名寄せ.履歴(注文.番号()).統合する(注文.番号(), 顧客);
        EC注文 確定後 = 注文.顧客を確定する();
        名寄せ.追記する(行);
        注文一覧.状態を記録する(注文.番号(), 確定後.状態());
        監査.記録する(監査操作.更新, new 記録の対象(対象表, 注文.番号().値()), "EC 顧客を顧客 " + 顧客.値() + " に統合しました");
    }

    private EC注文 注文(EC注文番号 番号) {
        return 注文一覧.探す(番号).orElseThrow(() -> new 業務ルール違反("EC 注文が見つかりません"));
    }
}
