package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.業務ルール違反;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

/**
 * EC 注文（集約ルート）。EC の注文番号で識別する。全明細の商品が対応表にあれば「取込済」、無ければ「保留」。
 * 値は変えず、操作は新しい注文を返す。遷移できないときは、何も変えず業務ルール違反にする。
 * 中身（配送先・顧客）は個人情報なので、文字列表現（ログ）に出さない。
 */
@AggregateRoot
public record EC注文(@Identity EC注文番号 番号, EC注文の内容 内容, EC注文の状態 状態) {

    public static EC注文 取り込む(EC注文番号 番号, EC注文の内容 内容, EC商品対応の一覧 対応) {
        EC注文の状態 状態 = 対応.すべて対応する(内容.明細()) ? EC注文の状態.取込済 : EC注文の状態.保留;
        return new EC注文(番号, 内容, 状態);
    }

    /** 対応表が変わったあとに、保留の注文を取り込む。まだ対応表に無い商品があれば、断る。 */
    public EC注文 対応を適用する(EC商品対応の一覧 対応) {
        if (状態 != EC注文の状態.保留) {
            throw new 業務ルール違反("対応を適用できるのは、保留の注文だけです（いまは「" + 状態 + "」）");
        }
        if (!対応.すべて対応する(内容.明細())) {
            throw new 業務ルール違反("対応表に無い商品があります");
        }
        return 進める(EC注文の状態.取込済, "対応を適用できるのは、保留の注文だけです");
    }

    /**
     * 顧客を結べるか確かめる（統合か、新規登録の前）。取込済のときだけ。結びは状態に含めないので、状態は変えない。
     * 結びの有無と解除は名寄せの履歴が持ち、解除しても、引当・出荷の状態は動かさない。
     */
    public void 顧客を結べるか確かめる() {
        if (状態 != EC注文の状態.取込済) {
            throw new 業務ルール違反("顧客を結べるのは、取込済の注文だけです（いまは「" + 状態 + "」）");
        }
    }

    /** EC 側のキャンセルを反映する。キャンセル済みでなければ、どの状態からもできる。 */
    public EC注文 キャンセルする() {
        return 進める(EC注文の状態.キャンセル, "キャンセルできるのは、キャンセル前の注文だけです");
    }

    private EC注文 進める(EC注文の状態 先, String 断る文) {
        if (!状態.進められる(先)) {
            throw new 業務ルール違反(断る文 + "（いまは「" + 状態 + "」）");
        }
        return new EC注文(番号, 内容, 先);
    }

    @Override
    public String toString() {
        return "EC注文(" + 番号.値() + ", " + 状態 + ")";
    }
}
