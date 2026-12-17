package com.example.salesmanagement.proposal.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.最終購入からの期間;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.案内可の顧客;
import com.example.salesmanagement.shared.案内可の顧客の集まり;
import com.example.salesmanagement.shared.案内可の顧客の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.購買の条件;
import com.example.salesmanagement.shared.購買の条件に合う顧客の照会;
import com.example.salesmanagement.shared.顧客番号;
import com.example.salesmanagement.shared.顧客番号の一覧;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/**
 * 案内対象の抽出。購買の窓口で候補を取り、案内可の窓口で絞る。件数は全体を数え、一覧は上限で切る（US-17、IT10 Q28）。
 */
class 案内対象の抽出Test {

    private static final ZoneId 東京 = ZoneId.of("Asia/Tokyo");
    private static final Clock 時計 = Clock.fixed(Instant.parse("2030-06-30T03:00:00Z"), 東京);
    private static final 監査の記録 記録なし = (操作, 対象, 備考) -> {
    };
    private static final 案内抽出条件 条件 = 案内抽出条件.of("MEAT", 最終購入からの期間.以上前(90), ギフト実績の指定.問わない,
            来店回数の範囲.なし());

    @Test
    void 購買の条件に合う顧客のうち案内可の顧客だけを氏名つきで返す() {
        List<List<顧客番号>> 受け取った候補 = new ArrayList<>();
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> 番号の一覧(1, 2, 3);
        案内可の顧客の照会 案内可 = 候補 -> {
            受け取った候補.add(候補);
            return new 案内可の顧客の集まり(List.of(顧客(1), 顧客(3)));
        };

        案内対象の抽出結果 結果 = new 案内対象の抽出(購買, 案内可, 記録なし, 時計).抽出する(条件);

        assertThat(結果.件数()).isEqualTo(2);
        assertThat(結果.顧客()).extracting(案内可の顧客::氏名).containsExactly("氏名1", "氏名3");
        assertThat(結果.上限を超えた()).isFalse();
        assertThat(受け取った候補).hasSize(1).first().isEqualTo(番号のリスト(1, 2, 3));
    }

    @Test
    void 購買の条件へは_今日を基準日にした範囲を渡す() {
        List<購買の条件> 渡した条件 = new ArrayList<>();
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> {
            渡した条件.add(購買の条件);
            return 顧客番号の一覧.空();
        };

        new 案内対象の抽出(購買, 候補 -> new 案内可の顧客の集まり(List.of()), 記録なし, 時計).抽出する(条件);

        // 2030-06-30 の 90 日前は 2030-04-01
        assertThat(渡した条件.getFirst().最終購入日().以前()).isEqualTo(LocalDate.of(2030, 4, 1));
        assertThat(渡した条件.getFirst().商品分類コード()).isEqualTo("MEAT");
    }

    @Test
    void 候補が1000件を超えると分けて問い合わせる() {
        List<Integer> 件数 = new ArrayList<>();
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> 番号の一覧(IntStream.rangeClosed(1, 2_500).toArray());
        案内可の顧客の照会 案内可 = 候補 -> {
            件数.add(候補.size());
            return new 案内可の顧客の集まり(List.of());
        };

        new 案内対象の抽出(購買, 案内可, 記録なし, 時計).抽出する(条件);

        assertThat(件数).containsExactly(1_000, 1_000, 500);
    }

    @Test
    void 一覧は上限の500件で切り_件数は全体を数える() {
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> 番号の一覧(IntStream.rangeClosed(1, 700).toArray());
        案内可の顧客の照会 案内可 = 候補 -> new 案内可の顧客の集まり(
                候補.stream().map(番号 -> new 案内可の顧客(番号, "氏名")).toList());

        案内対象の抽出結果 結果 = new 案内対象の抽出(購買, 案内可, 記録なし, 時計).抽出する(条件);

        assertThat(結果.件数()).isEqualTo(700);
        assertThat(結果.顧客()).hasSize(案内対象の抽出.一覧の上限);
        assertThat(結果.上限を超えた()).isTrue();
    }

    @Test
    void 合う顧客がいないときは0件を返す() {
        案内対象の抽出結果 結果 = new 案内対象の抽出(購買の条件 -> 顧客番号の一覧.空(),
                候補 -> new 案内可の顧客の集まり(List.of()), 記録なし, 時計).抽出する(条件);

        assertThat(結果.件数()).isZero();
        assertThat(結果.顧客()).isEmpty();
        assertThat(結果.上限を超えた()).isFalse();
    }

    @Test
    void 抽出したことと件数だけを監査に残す() {
        List<String> 残したもの = new ArrayList<>();
        監査の記録 監査 = (操作, 対象, 備考) -> 残したもの.add(操作 + "|" + 対象.テーブル名() + "|" + 対象.レコードID() + "|" + 備考);
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> 番号の一覧(1, 2);

        new 案内対象の抽出(購買, 候補 -> new 案内可の顧客の集まり(List.of(顧客(1))), 監査, 時計).抽出する(条件);

        // 氏名・顧客番号・条件の値（MEAT など）は残さない
        assertThat(残したもの).containsExactly(監査操作.閲覧 + "|案内抽出|-|案内対象を抽出（1 件）");
    }

    @Test
    void 条件の指定がない抽出は作れない() {
        assertThatThrownBy(案内抽出条件::指定なし).isInstanceOf(業務ルール違反.class);
    }

    private static 顧客番号の一覧 番号の一覧(int... 番号) {
        return new 顧客番号の一覧(番号のリスト(番号));
    }

    private static List<顧客番号> 番号のリスト(int... 番号) {
        return IntStream.of(番号).mapToObj(n -> new 顧客番号("CST%06d".formatted(n))).toList();
    }

    private static 案内可の顧客 顧客(int 番号) {
        return new 案内可の顧客(new 顧客番号("CST%06d".formatted(番号)), "氏名" + 番号);
    }
}
