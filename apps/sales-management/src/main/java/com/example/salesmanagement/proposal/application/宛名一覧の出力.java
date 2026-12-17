package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.宛名;
import com.example.salesmanagement.proposal.domain.宛名一覧;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

/**
 * 案内の対象から、宛名一覧（印刷用）を作る（US-18 の一部）。除外した顧客は除く。
 * 一覧の上限を超える条件では作らない（途中までの宛名を、全員分と見間違えないため）。
 * 出したことと件数だけを監査に残し、氏名・電話番号は残さない。
 */
@Service
public class 宛名一覧の出力 {

    private final 案内対象の抽出 抽出;
    private final 監査の記録 監査;

    public 宛名一覧の出力(案内対象の抽出 抽出, 監査の記録 監査) {
        this.抽出 = 抽出;
        this.監査 = 監査;
    }

    public 宛名一覧 出力する(案内抽出条件 条件, List<顧客番号> 除外) {
        案内対象の抽出結果 結果 = 抽出.表示し直す(条件);
        if (結果.上限を超えた()) {
            throw new 業務ルール違反("条件に合う顧客が " + 結果.件数() + " 件あります。宛名は " + 案内対象の抽出.一覧の上限
                    + " 件までです。条件を絞ってください");
        }
        宛名一覧 宛名 = new 宛名一覧(結果.顧客().stream()
                .filter(顧客 -> !除外.contains(顧客.顧客番号()))
                .map(顧客 -> new 宛名(顧客.氏名(), Objects.requireNonNullElse(顧客.電話番号(), "")))
                .toList());
        // 出したことと件数だけを残す。氏名・電話番号・顧客番号は残さない
        監査.記録する(監査操作.閲覧, new 記録の対象("案内宛名", "-"), "宛名一覧を出力（" + 宛名.件数() + " 件）");
        return 宛名;
    }
}
