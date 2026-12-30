package com.example.salesmanagement.ecorder.domain;

import com.example.salesmanagement.shared.EC売上の行;
import com.example.salesmanagement.shared.EC売上の行の一覧;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
     * 顧客を結べるか確かめる（統合か、新規登録の前）。結びは引当・出荷とは別の軸なので、断るのは、保留（商品がまだ
     * 結べていない）とキャンセルだけ。引当済・出荷済でも結べる（解除したあとの結び直しのため）。状態は変えない。
     * 結びの有無と解除は名寄せの履歴が持ち、解除しても、引当・出荷の状態は動かさない。
     */
    public void 顧客を結べるか確かめる() {
        if (!状態.顧客を結べる()) {
            throw new 業務ルール違反("顧客を結べるのは、保留とキャンセルを除く注文だけです（いまは「" + 状態 + "」）");
        }
    }

    /**
     * 引当の行を求める。取込済か引当待ちで、顧客を結んでいる注文だけ。明細の EC 商品を自社の商品に直し、
     * 同じ商品は数量を足す（並びは、最初に出た順）。
     */
    public EC引当の行の一覧 引当の行(EC商品対応の一覧 対応, boolean 顧客を結んだ) {
        if (!状態.引き当てられる()) {
            throw new 業務ルール違反("引き当てられるのは、取込済か引当待ちの注文だけです（いまは「" + 状態 + "」）");
        }
        if (!顧客を結んだ) {
            throw new 業務ルール違反("顧客を結んでから引き当ててください");
        }
        return 行の一覧(対応);
    }

    private EC引当の行の一覧 行の一覧(EC商品対応の一覧 対応) {
        Map<商品コード, Integer> 数量 = new LinkedHashMap<>();
        内容.明細().明細().forEach(行 -> 数量.merge(
                対応.商品(行.商品()).orElseThrow(() -> new 業務ルール違反("対応表に無い商品があります")), 行.数量(), Integer::sum));
        return new EC引当の行の一覧(数量.entrySet().stream().map(組 -> new EC引当の行(組.getKey(), 組.getValue())).toList());
    }

    /** 出荷の行を求める（引当と同じ、自社の商品と数量）。出荷指示済の注文だけ。配送方法を決める材料になる。 */
    public EC引当の行の一覧 出荷の行(EC商品対応の一覧 対応) {
        if (状態 != EC注文の状態.出荷指示済) {
            throw new 業務ルール違反("出荷を記録できるのは、出荷指示済の注文だけです（いまは「" + 状態 + "」）");
        }
        return 行の一覧(対応);
    }

    /** 品目を示すための行を求める。状態を問わない（取り消された出荷指示の行にも、何を梱包していたかを出す）。 */
    public EC引当の行の一覧 品の行(EC商品対応の一覧 対応) {
        return 行の一覧(対応);
    }

    /** 売上の行を求める。EC 商品を自社の商品に直し、金額は明細の金額（行合計）のまま。出荷指示済の注文だけ。 */
    public EC売上の行の一覧 売上の行(EC商品対応の一覧 対応) {
        if (状態 != EC注文の状態.出荷指示済) {
            throw new 業務ルール違反("売上を計上できるのは、出荷指示済の注文だけです（いまは「" + 状態 + "」）");
        }
        List<EC売上の行> 売上の行 = new ArrayList<>();
        内容.明細().明細().forEach(行 -> 売上の行.add(new EC売上の行(
                対応.商品(行.商品()).orElseThrow(() -> new 業務ルール違反("対応表に無い商品があります")), 行.数量(), 行.金額())));
        return new EC売上の行の一覧(売上の行);
    }

    /** 在庫が足りなかったので、引当待ちにする。 */
    public EC注文 引当待ちにする() {
        return 進める(EC注文の状態.引当待ち, "引当待ちにできるのは、取込済の注文だけです");
    }

    /** 全明細を引き当てた。 */
    public EC注文 引き当てる() {
        return 進める(EC注文の状態.引当済, "引き当てられるのは、取込済か引当待ちの注文だけです");
    }

    /** 梱包・出荷を指示する。引き当てた注文だけ。 */
    public EC注文 出荷を指示する() {
        return 進める(EC注文の状態.出荷指示済, "出荷を指示できるのは、引当済の注文だけです");
    }

    /** 出荷を記録する（配送番号の入力のあと）。出荷指示済の注文だけ。 */
    public EC注文 出荷を記録する() {
        return 進める(EC注文の状態.出荷済, "出荷を記録できるのは、出荷指示済の注文だけです");
    }

    /** キャンセルするとき、引当を戻す必要があるか（引当済と出荷指示済。出荷前のキャンセル。G6）。 */
    public boolean 引当を戻す必要がある() {
        return 状態.引当を戻す必要がある();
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
