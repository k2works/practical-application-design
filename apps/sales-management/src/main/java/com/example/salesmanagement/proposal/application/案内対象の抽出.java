package com.example.salesmanagement.proposal.application;

import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.shared.案内可の顧客;
import com.example.salesmanagement.shared.案内可の顧客の照会;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.購買の条件に合う顧客の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;

/**
 * 案内の対象を、購買の条件で抽出する（US-17）。購買の記録を持つ側に候補を問い合わせ、案内可否を持つ側で案内可の顧客に絞る。
 * 表は直接読まず、2 つの窓口だけを使う（ADR-017）。
 */
@Service
public class 案内対象の抽出 {

    /** 一覧に出す件数の上限（IT10 Q28）。超えたら、件数だけを示す。 */
    public static final int 一覧の上限 = 500;

    /** 案内可の窓口へ 1 回に渡す候補の数。引数の上限の内に収める。 */
    static final int 照会の分割 = 1_000;

    private final 購買の条件に合う顧客の照会 購買;
    private final 案内可の顧客の照会 案内可;
    private final 監査の記録 監査;
    private final Clock 時計;

    public 案内対象の抽出(購買の条件に合う顧客の照会 購買, 案内可の顧客の照会 案内可, 監査の記録 監査, Clock 時計) {
        this.購買 = 購買;
        this.案内可 = 案内可;
        this.監査 = 監査;
        this.時計 = 時計;
    }

    public 案内対象の抽出結果 抽出する(案内抽出条件 条件) {
        List<顧客番号> 候補 = 購買.照会する(条件.購買の条件(LocalDate.now(時計))).番号();
        List<案内可の顧客> 案内可の顧客 = IntStream.iterate(0, 先頭 -> 先頭 < 候補.size(), 先頭 -> 先頭 + 照会の分割)
                .mapToObj(先頭 -> 候補.subList(先頭, Math.min(先頭 + 照会の分割, 候補.size())))
                .flatMap(範囲 -> 案内可.絞る(範囲).顧客().stream())
                .toList();
        // 抽出したことと件数だけを残す。氏名・顧客番号・条件の値は残さない
        監査.記録する(監査操作.閲覧, new 記録の対象("案内抽出", "-"), "案内対象を抽出（" + 案内可の顧客.size() + " 件）");
        return new 案内対象の抽出結果(案内可の顧客.size(), 案内可の顧客.stream().limit(一覧の上限).toList());
    }
}
