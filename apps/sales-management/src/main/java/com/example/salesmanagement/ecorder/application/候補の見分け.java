package com.example.salesmanagement.ecorder.application;

import com.example.salesmanagement.ecorder.domain.統合の候補;
import com.example.salesmanagement.shared.最終来店日の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客の窓口;
import com.example.salesmanagement.shared.顧客の表示;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** 統合の相手を、同姓同名でも見分けられる形（フリガナ・伏せた電話・最終来店日）にする。最終来店日は 1 回の照会で取る。 */
@Component
class 候補の見分け {

    private final 顧客の窓口 窓口;
    private final 最終来店日の照会 来店日;

    候補の見分け(顧客の窓口 窓口, 最終来店日の照会 来店日) {
        this.窓口 = 窓口;
        this.来店日 = 来店日;
    }

    List<候補の表示> 候補を見分ける(List<統合の候補> 案の一覧) {
        var 最終来店 = 来店日.照会する(案の一覧.stream().map(統合の候補::顧客).toList());
        return 案の一覧.stream()
                .flatMap(案 -> 窓口.表示(案.顧客()).map(表示 -> new 候補の表示(表示, 案.電話の一致(), 案.メールの一致(),
                        最終来店.顧客の(案.顧客()))).stream())
                .toList();
    }

    Optional<顧客の表示> 統合先を見せる(Optional<顧客番号> 統合先) {
        return 統合先.flatMap(窓口::表示);
    }

    /** 顧客番号の手入力。見つからなければ、理由つきで断る。 */
    候補の表示 相手を確かめる(顧客番号 顧客) {
        顧客の表示 表示 = 窓口.表示(顧客).orElseThrow(() -> new 業務ルール違反("顧客が見つかりません。顧客番号を確かめてください"));
        return new 候補の表示(表示, false, false, 来店日.照会する(List.of(顧客)).顧客の(顧客));
    }
}
