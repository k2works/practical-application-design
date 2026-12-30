package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC商品対応リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC引当の行の一覧;
import com.example.salesmanagement.ecorder.domain.EC引当リポジトリ;
import com.example.salesmanagement.ecorder.domain.EC注文;
import com.example.salesmanagement.ecorder.domain.EC注文番号;
import com.example.salesmanagement.shared.EC売上の行の一覧;
import com.example.salesmanagement.shared.在庫の引当の窓口;
import com.example.salesmanagement.shared.引当番号の一覧;
import com.example.salesmanagement.shared.必要な商品;
import com.example.salesmanagement.shared.必要な商品の一覧;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** EC 注文のための在庫の手配。在庫の窓口と、EC 注文が持つ引当の記録をまとめる。取引は、呼ぶ側が持つ。 */
@Component
public class 在庫の手配 {

    private final 在庫の引当の窓口 窓口;
    private final EC引当リポジトリ 引当一覧;
    private final EC商品対応リポジトリ 対応;
    private final 配送の手配 配送;

    public 在庫の手配(在庫の引当の窓口 窓口, EC引当リポジトリ 引当一覧, EC商品対応リポジトリ 対応, 配送の手配 配送) {
        this.窓口 = 窓口;
        this.引当一覧 = 引当一覧;
        this.対応 = 対応;
        this.配送 = 配送;
    }

    /**
     * 引き当てる行を求める。引き当てられない注文（顧客を結んでいない・状態が合わない）は、理由つきで断る。
     * 冷蔵と冷凍が混ざる注文も断る（G10 案 B。仮）。在庫の引当より前なので、引当も記録も残らない。
     */
    public EC引当の行の一覧 行(EC注文 注文, boolean 顧客を結んだ) {
        EC引当の行の一覧 行 = 注文.引当の行(対応.現在の対応(), 顧客を結んだ);
        配送.混在を断る(行);
        return 行;
    }

    /** 出荷の行を求める。出荷指示済の注文だけ。 */
    public EC引当の行の一覧 出荷の行(EC注文 注文) {
        return 注文.出荷の行(対応.現在の対応());
    }

    /** 売上の行を求める。出荷指示済の注文だけ。 */
    public EC売上の行の一覧 売上の行(EC注文 注文) {
        return 注文.売上の行(対応.現在の対応());
    }

    /** 持っている引当を、すべて出庫済にする（出荷を記録するとき）。 */
    public void 出庫する(EC注文番号 番号) {
        引当一覧.持っている引当(番号).番号の並び().forEach(窓口::出庫する);
    }

    /** 全行が、いまの在庫で足りるか。書き込まない。 */
    public boolean 足りる(EC引当の行の一覧 行) {
        return 窓口.足りる(new 必要な商品の一覧(行.行().map(行1 -> new 必要な商品(行1.商品(), 行1.数量())).toList()));
    }

    /** 全行を引き当て、持った引当として記録する。 */
    public void 引き当てる(EC注文番号 番号, EC引当の行の一覧 行) {
        List<String> 引当 = new ArrayList<>();
        行.行().forEach(行1 -> 窓口.引き当てる(行1.商品(), 行1.数量(), 番号.値()).番号の並び().forEach(引当::add));
        引当一覧.記録する(番号, new 引当番号の一覧(引当));
    }

    /** 持っている引当を、すべて戻す（取り消す）。 */
    public void 戻す(EC注文番号 番号) {
        引当番号の一覧 持っている = 引当一覧.持っている引当(番号);
        持っている.番号の並び().forEach(窓口::取り消す);
        引当一覧.戻した(番号, 持っている);
    }
}
