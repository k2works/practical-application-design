package com.example.salesmanagement.proposal.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.最終購入からの期間;
import com.example.salesmanagement.proposal.domain.抽出された顧客;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.分類の商品の照会;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.監査操作;
import com.example.salesmanagement.shared.案内可の顧客;
import com.example.salesmanagement.shared.案内可の顧客の集まり;
import com.example.salesmanagement.shared.案内可の顧客の照会;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.購買の実績;
import com.example.salesmanagement.shared.購買の実績の集まり;
import com.example.salesmanagement.shared.購買の条件;
import com.example.salesmanagement.shared.購買の条件に合う顧客の照会;
import com.example.salesmanagement.shared.顧客番号;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/**
 * 案内対象の抽出。分類を商品に展開し、購買の窓口で候補を取り、案内可の窓口で絞る。件数は全体を数え、一覧は上限で切る
 * （US-17、IT10 Q28）。
 */
class 案内対象の抽出Test {

    private static final ZoneId 東京 = ZoneId.of("Asia/Tokyo");
    private static final Clock 時計 = Clock.fixed(Instant.parse("2030-06-30T03:00:00Z"), 東京);
    private static final 監査の記録 記録なし = (操作, 対象, 備考) -> {
    };
    private static final 案内抽出条件 条件 = 案内抽出条件.of("MEAT", 最終購入からの期間.以上前(90), ギフト実績の指定.問わない,
            来店回数の範囲.なし());
    private static final 分類の商品の照会 肉の商品 = 分類 -> 商品(分類, 3);

    @Test
    void 購買の条件に合う顧客のうち案内可の顧客だけを氏名つきで返す() {
        List<List<顧客番号>> 受け取った候補 = new ArrayList<>();
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> 番号の一覧(1, 2, 3);
        案内可の顧客の照会 案内可 = 候補 -> {
            受け取った候補.add(候補);
            return new 案内可の顧客の集まり(List.of(顧客(1), 顧客(3)));
        };

        案内対象の抽出結果 結果 = 抽出(購買, 案内可).抽出する(条件);

        assertThat(結果.件数()).isEqualTo(2);
        assertThat(結果.顧客()).extracting(抽出された顧客::氏名).containsExactly("氏名1", "氏名3");
        assertThat(結果.上限を超えた()).isFalse();
        assertThat(受け取った候補).hasSize(1).first().isEqualTo(番号のリスト(1, 2, 3));
    }

    @Test
    void 購買の条件へは_今日を基準日にした範囲と展開した商品を渡す() {
        List<購買の条件> 渡した条件 = new ArrayList<>();
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> {
            渡した条件.add(購買の条件);
            return 購買の実績の集まり.空();
        };

        抽出(購買, 候補 -> new 案内可の顧客の集まり(List.of())).抽出する(条件);

        // 2030-06-30 の 90 日前は 2030-04-01
        assertThat(渡した条件.getFirst().最終購入日().以前()).isEqualTo(LocalDate.of(2030, 4, 1));
        assertThat(渡した条件.getFirst().買った商品().コード()).extracting(商品コード::値)
                .containsExactly("MEAT-1", "MEAT-2", "MEAT-3");
        // ギフトを問わないときは、ギフトの商品は空
        assertThat(渡した条件.getFirst().ギフトの商品().コード()).isEmpty();
    }

    @Test
    void 分類を指定しない条件は_商品を指定しないで渡す() {
        List<購買の条件> 渡した条件 = new ArrayList<>();
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> {
            渡した条件.add(購買の条件);
            return 購買の実績の集まり.空();
        };
        案内抽出条件 分類なし = 案内抽出条件.of(null, 最終購入からの期間.以内(30), ギフト実績の指定.問わない, 来店回数の範囲.なし());

        抽出(購買, 候補 -> new 案内可の顧客の集まり(List.of())).抽出する(分類なし);

        assertThat(渡した条件.getFirst().買った商品()).isNull();
    }

    @Test
    void ギフトの条件は_ギフト分類の商品に展開して渡す() {
        List<購買の条件> 渡した条件 = new ArrayList<>();
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> {
            渡した条件.add(購買の条件);
            return 購買の実績の集まり.空();
        };
        案内抽出条件 ギフトあり = 案内抽出条件.of(null, 最終購入からの期間.問わない(), ギフト実績の指定.あり, 来店回数の範囲.なし());

        抽出(購買, 候補 -> new 案内可の顧客の集まり(List.of())).抽出する(ギフトあり);

        assertThat(渡した条件.getFirst().ギフトの商品().コード()).extracting(商品コード::値)
                .containsExactly("GIFT-1", "GIFT-2", "GIFT-3");
    }

    @Test
    void 候補が1000件を超えると分けて問い合わせる() {
        List<Integer> 件数 = new ArrayList<>();
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> 番号の一覧(IntStream.rangeClosed(1, 2_500).toArray());
        案内可の顧客の照会 案内可 = 候補 -> {
            件数.add(候補.size());
            return new 案内可の顧客の集まり(List.of());
        };

        抽出(購買, 案内可).抽出する(条件);

        assertThat(件数).containsExactly(1_000, 1_000, 500);
    }

    @Test
    void 一覧は上限の500件で切り_件数は全体を数える() {
        案内対象の抽出結果 結果 = 全員が案内可の抽出(700).抽出する(条件);

        assertThat(結果.件数()).isEqualTo(700);
        assertThat(結果.顧客()).hasSize(案内対象の抽出.既定の一覧の上限);
        assertThat(結果.上限を超えた()).isTrue();
    }

    @Test
    void 一覧の上限は_差し替えられ_超えたら一覧を切る() {
        案内対象の抽出結果 超え = 上限つきの抽出(5, 3).抽出する(条件);
        案内対象の抽出結果 ちょうど = 上限つきの抽出(3, 3).抽出する(条件);

        assertThat(超え.件数()).isEqualTo(5);
        assertThat(超え.顧客()).hasSize(3);
        assertThat(超え.上限を超えた()).isTrue();
        assertThat(ちょうど.顧客()).hasSize(3);
        assertThat(ちょうど.上限を超えた()).isFalse();
    }

    @Test
    void 一覧の上限が1未満なら_作れない() {
        assertThatThrownBy(() -> 上限つきの抽出(1, 0)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 一覧の上限の既定は500() {
        assertThat(全員が案内可の抽出(1).一覧の上限()).isEqualTo(500);
    }
    @Test
    void ちょうど500件なら全部出し_501件なら500件に切る() {
        案内対象の抽出結果 ちょうど = 全員が案内可の抽出(500).抽出する(条件);
        案内対象の抽出結果 超え = 全員が案内可の抽出(501).抽出する(条件);

        assertThat(ちょうど.件数()).isEqualTo(500);
        assertThat(ちょうど.顧客()).hasSize(500);
        assertThat(ちょうど.上限を超えた()).isFalse();
        assertThat(超え.件数()).isEqualTo(501);
        assertThat(超え.顧客()).hasSize(500);
        assertThat(超え.上限を超えた()).isTrue();
    }

    @Test
    void 合う顧客がいないときは0件を返す() {
        案内対象の抽出結果 結果 = 抽出(購買の条件 -> 購買の実績の集まり.空(), 候補 -> new 案内可の顧客の集まり(List.of())).抽出する(条件);

        assertThat(結果.件数()).isZero();
        assertThat(結果.顧客()).isEmpty();
        assertThat(結果.上限を超えた()).isFalse();
    }

    @Test
    void 分類の商品が1000件ちょうどなら受け付け_1001件なら断る() {
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> 購買の実績の集まり.空();
        案内可の顧客の照会 案内可 = 候補 -> new 案内可の顧客の集まり(List.of());

        案内対象の抽出 ちょうど = new 案内対象の抽出(new 購買の候補(分類 -> 商品(分類, 1_000), 購買, 時計), 案内可, 記録なし);
        案内対象の抽出 超え = new 案内対象の抽出(new 購買の候補(分類 -> 商品(分類, 1_001), 購買, 時計), 案内可, 記録なし);

        assertThat(ちょうど.抽出する(条件).件数()).isZero();
        assertThatThrownBy(() -> 超え.抽出する(条件))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("分類を絞ってください");
    }

    @Test
    void 抽出したことと件数だけを監査に残す() {
        List<String> 残したもの = new ArrayList<>();
        監査の記録 監査 = (操作, 対象, 備考) -> 残したもの.add(操作 + "|" + 対象.テーブル名() + "|" + 対象.レコードID() + "|" + 備考);
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> 番号の一覧(1, 2);

        new 案内対象の抽出(new 購買の候補(肉の商品, 購買, 時計), 候補 -> new 案内可の顧客の集まり(List.of(顧客(1))), 監査).抽出する(条件);

        // 氏名・顧客番号・条件の値（MEAT など）は残さない
        assertThat(残したもの).containsExactly(監査操作.閲覧 + "|案内抽出|-|案内対象を抽出（1 件）");
    }

    @Test
    void 一覧の顧客は_最終購入日と来店回数を氏名と並べて持つ() {
        購買の条件に合う顧客の照会 購買 = 購買の条件 -> new 購買の実績の集まり(List.of(
                new 購買の実績(new 顧客番号("CST000001"), LocalDate.of(2030, 3, 5), 4),
                new 購買の実績(new 顧客番号("CST000002"), LocalDate.of(2029, 12, 24), 1),
                new 購買の実績(new 顧客番号("CST000003"), LocalDate.of(2030, 6, 1), 2)));
        案内可の顧客の照会 案内可 = 候補 -> new 案内可の顧客の集まり(List.of(顧客(1), 顧客(3)));

        案内対象の抽出結果 結果 = 抽出(購買, 案内可).抽出する(条件);

        assertThat(結果.顧客()).containsExactly(
                new 抽出された顧客(new 顧客番号("CST000001"), "氏名1", LocalDate.of(2030, 3, 5), 4),
                new 抽出された顧客(new 顧客番号("CST000003"), "氏名3", LocalDate.of(2030, 6, 1), 2));
    }

    @Test
    void 表示し直しは監査を残さない() {
        List<String> 残したもの = new ArrayList<>();
        監査の記録 監査 = (操作, 対象, 備考) -> 残したもの.add(備考);
        案内対象の抽出 抽出 = new 案内対象の抽出(new 購買の候補(肉の商品, 購買の条件 -> 番号の一覧(1, 2), 時計),
                候補 -> new 案内可の顧客の集まり(List.of(顧客(1))), 監査);

        案内対象の抽出結果 し直し = 抽出.表示し直す(条件);
        抽出.抽出する(条件);

        assertThat(し直し.件数()).isEqualTo(1);
        assertThat(残したもの).containsExactly("案内対象を抽出（1 件）");
    }

    @Test
    void 条件の指定がない抽出は作れない() {
        assertThatThrownBy(案内抽出条件::指定なし).isInstanceOf(業務ルール違反.class);
    }

    private static 案内対象の抽出 抽出(購買の条件に合う顧客の照会 購買, 案内可の顧客の照会 案内可) {
        return new 案内対象の抽出(new 購買の候補(肉の商品, 購買, 時計), 案内可, 記録なし);
    }

    private static 案内対象の抽出 全員が案内可の抽出(int 件数) {
        return 抽出(購買の条件 -> 番号の一覧(IntStream.rangeClosed(1, 件数).toArray()),
                候補 -> new 案内可の顧客の集まり(候補.stream().map(番号 -> new 案内可の顧客(番号, "氏名")).toList()));
    }

    private static 案内対象の抽出 上限つきの抽出(int 件数, int 上限) {
        return new 案内対象の抽出(new 購買の候補(肉の商品, 購買の条件 -> 番号の一覧(IntStream.rangeClosed(1, 件数).toArray()), 時計),
                候補 -> new 案内可の顧客の集まり(候補.stream().map(番号 -> new 案内可の顧客(番号, "氏名")).toList()), 記録なし, 上限);
    }
    private static 商品コードの一覧 商品(String 分類, int 件数) {
        String 接頭 = "GIFT".equals(分類) ? "GIFT" : "MEAT";
        return new 商品コードの一覧(IntStream.rangeClosed(1, 件数).mapToObj(n -> new 商品コード(接頭 + "-" + n)).toList());
    }

    private static 購買の実績の集まり 番号の一覧(int... 番号) {
        return new 購買の実績の集まり(IntStream.of(番号).mapToObj(n -> 実績(n, 1)).toList());
    }

    private static 購買の実績 実績(int 番号, int 来店回数) {
        return new 購買の実績(new 顧客番号("CST%06d".formatted(番号)), LocalDate.of(2030, 4, 1), 来店回数);
    }

    private static List<顧客番号> 番号のリスト(int... 番号) {
        return IntStream.of(番号).mapToObj(n -> new 顧客番号("CST%06d".formatted(n))).toList();
    }

    private static 案内可の顧客 顧客(int 番号) {
        return new 案内可の顧客(new 顧客番号("CST%06d".formatted(番号)), "氏名" + 番号);
    }
}
