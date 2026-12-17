package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.抽出された顧客;
import com.example.salesmanagement.shared.案内可の顧客;
import com.example.salesmanagement.shared.案内可の顧客の照会;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.購買の実績;
import com.example.salesmanagement.shared.購買の実績の集まり;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 案内の対象を、購買の条件で抽出する（US-17）。購買の記録から候補を取り（{@link 購買の候補}）、案内可否を持つ側で案内可の顧客に絞る。
 * 表は直接読まず、窓口だけを使う（ADR-017）。
 */
@Service
public final class 案内対象の抽出 {

    /** 一覧に出す件数の上限の既定（IT10 Q28）。超えたら、件数だけを示す。設定（sales.proposal.list-limit）で差し替えられる。 */
    public static final int 既定の一覧の上限 = 500;

    /** 一覧の上限の下限。これ未満の設定は、起動時に断る。 */
    static final int 最小の上限 = 1;

    /** 案内可の窓口へ 1 回に渡す候補の数。引数の上限の内に収める。 */
    static final int 照会の分割 = 1_000;

    private final 購買の候補 購買の候補;
    private final 案内可の顧客の照会 案内可;
    private final 監査の記録 監査;
    private final int 上限;

    @Autowired
    public 案内対象の抽出(購買の候補 購買の候補, 案内可の顧客の照会 案内可, 監査の記録 監査,
            @Value("${sales.proposal.list-limit:500}") int 上限) {
        this.購買の候補 = 購買の候補;
        this.案内可 = 案内可;
        this.監査 = 監査;
        if (上限 < 最小の上限) {
            throw new IllegalArgumentException("一覧の上限は 1 以上にしてください: " + 上限);
        }
        this.上限 = 上限;
    }

    public 案内対象の抽出(購買の候補 購買の候補, 案内可の顧客の照会 案内可, 監査の記録 監査) {
        this(購買の候補, 案内可, 監査, 既定の一覧の上限);
    }

    /** 一覧に出す件数の上限。 */
    public int 一覧の上限() {
        return 上限;
    }

    /** 条件を指定して抽出する。抽出したことと件数だけを、監査に 1 回残す。 */
    public 案内対象の抽出結果 抽出する(案内抽出条件 条件) {
        案内対象の抽出結果 結果 = 絞る(条件);
        // 抽出したことと件数だけを残す。氏名・顧客番号・条件の値は残さない
        監査.記録する(監査操作.閲覧, new 記録の対象("案内抽出", "-"), "案内対象を抽出（" + 結果.件数() + " 件）");
        return 結果;
    }

    /**
     * 同じ条件で、一覧を表示し直す（除外・戻すのとき）。直前の抽出で見えた顧客の一部を見せるだけで、新しい閲覧ではないので、
     * 監査は残さない。
     */
    public 案内対象の抽出結果 表示し直す(案内抽出条件 条件) {
        return 絞る(条件);
    }

    private 案内対象の抽出結果 絞る(案内抽出条件 条件) {
        購買の実績の集まり 候補 = 購買の候補.候補(条件);
        Map<顧客番号, 購買の実績> 実績 = 候補.実績().stream().collect(Collectors.toMap(購買の実績::顧客番号, Function.identity()));
        List<顧客番号> 番号 = 候補.番号().番号();
        List<抽出された顧客> 案内可の顧客 = IntStream.iterate(0, 先頭 -> 先頭 < 番号.size(), 先頭 -> 先頭 + 照会の分割)
                .mapToObj(先頭 -> 番号.subList(先頭, Math.min(先頭 + 照会の分割, 番号.size())))
                .flatMap(範囲 -> 案内可.絞る(範囲).顧客().stream())
                .map(顧客 -> 抽出された顧客(顧客, 実績.get(顧客.顧客番号())))
                .toList();
        return new 案内対象の抽出結果(案内可の顧客.size(), 案内可の顧客.stream().limit(上限).toList());
    }

    private static 抽出された顧客 抽出された顧客(案内可の顧客 顧客, 購買の実績 実績) {
        return new 抽出された顧客(顧客.顧客番号(), 顧客.氏名(), 顧客.電話番号(), 実績.最終購入日(), 実績.来店回数());
    }
}
