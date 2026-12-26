package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.EC注文明細;
import com.example.salesmanagement.ecorder.domain.統合の候補;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.最終来店日の照会;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客の窓口;
import com.example.salesmanagement.shared.顧客の表示;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * 統合の相手が同じ人かを見分ける材料（H21 の決定 1）。候補・手入力の相手は、同姓同名でも見分けられる形
 * （フリガナ・伏せた電話・最終来店日）にし、見た顧客の番号を閲覧として監査に残す（氏名などは書かない）。
 * 注文の中身には、対応表で結んだ自社の商品名を添える。
 */
@Component
class 見分けの材料 {

    private static final String 閲覧の備考 = "EC 顧客統合の画面で表示";

    private final 顧客の窓口 窓口;
    private final 最終来店日の照会 来店日;
    private final 商品の見せ方 商品;
    private final 監査の記録 監査;

    見分けの材料(顧客の窓口 窓口, 最終来店日の照会 来店日, 商品の見せ方 商品, 監査の記録 監査) {
        this.窓口 = 窓口;
        this.来店日 = 来店日;
        this.商品 = 商品;
        this.監査 = 監査;
    }

    List<候補の表示> 候補を見分ける(List<統合の候補> 案の一覧) {
        var 最終来店 = 来店日.照会する(案の一覧.stream().map(統合の候補::顧客).toList());
        var 候補 = 案の一覧.stream()
                .flatMap(案 -> 窓口.表示(案.顧客()).map(表示 -> new 候補の表示(表示, 案.電話の一致(), 案.メールの一致(),
                        最終来店.顧客の(案.顧客()))).stream())
                .toList();
        候補.forEach(見た -> 閲覧を残す(見た.顧客().顧客()));
        return 候補;
    }

    Optional<顧客の表示> 統合先を見せる(Optional<顧客番号> 統合先) {
        return 統合先.flatMap(窓口::表示);
    }

    /** 顧客番号の手入力。見つからなければ、理由つきで断る。見せた顧客の番号は、閲覧として残す。 */
    候補の表示 相手を確かめる(顧客番号 顧客) {
        顧客の表示 表示 = 窓口.表示(顧客).orElseThrow(() -> new 業務ルール違反("顧客が見つかりません。顧客番号を確かめてください"));
        閲覧を残す(顧客);
        return new 候補の表示(表示, false, false, 来店日.照会する(List.of(顧客)).顧客の(顧客));
    }

    List<明細の表示> 中身(List<EC注文明細> 明細) {
        return 商品.見せる(明細);
    }

    private void 閲覧を残す(顧客番号 顧客) {
        監査.記録する(監査操作.閲覧, new 記録の対象("顧客マスタ", 顧客.値()), 閲覧の備考);
    }
}
