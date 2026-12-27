package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.ecorder.domain.EC顧客;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客の窓口;
import com.example.salesmanagement.shared.顧客番号;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * EC 顧客を既存の顧客に結ぶ（US-37）。候補は人が確定し、自動では統合しない。統合・新規登録・解除は 1 つの取引で、
 * 注文番号の排他で直列にする。確定済みの販売の顧客は変えない（名寄せの行を足すだけ）。
 * 出荷前は EC 担当と管理者が解除でき、出荷後は管理者だけが、理由を書いて解除できる（名寄せの手続き）。
 */
@Service
public class EC顧客の統合 {

    private final EC注文リポジトリ 注文一覧;
    private final 名寄せの手続き 手続き;
    private final 顧客の窓口 顧客登録;

    EC顧客の統合(EC注文リポジトリ 注文一覧, 名寄せの手続き 手続き, 顧客の窓口 顧客登録) {
        this.注文一覧 = 注文一覧;
        this.手続き = 手続き;
        this.顧客登録 = 顧客登録;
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

    /** 理由なしで解除する（出荷前）。出荷後は理由が要るので、理由つきの解除を使う。 */
    @Transactional
    public void 解除する(EC注文番号 番号) {
        解除を進める(番号, null);
    }

    /** 解除する。出荷前は理由を省ける。出荷後は、管理者だけが、理由を書いてできる。 */
    @Transactional
    public void 解除する(EC注文番号 番号, String 理由の入力) {
        解除を進める(番号, 理由の入力);
    }

    private void 解除を進める(EC注文番号 番号, String 理由の入力) {
        注文一覧.押さえる(番号);
        手続き.解除する(注文(番号), 理由の入力);
    }

    private void 確定する(EC注文 注文, 顧客番号 顧客) {
        注文.顧客を結べるか確かめる();
        手続き.統合する(注文, 顧客);
    }

    private EC注文 注文(EC注文番号 番号) {
        return 注文一覧.探す(番号).orElseThrow(() -> new 業務ルール違反("EC 注文が見つかりません"));
    }
}
