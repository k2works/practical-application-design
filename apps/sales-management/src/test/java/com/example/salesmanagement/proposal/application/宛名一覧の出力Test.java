package com.example.salesmanagement.proposal.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.proposal.domain.宛名;
import com.example.salesmanagement.proposal.domain.宛名一覧;
import com.example.salesmanagement.proposal.domain.案内抽出条件;
import com.example.salesmanagement.proposal.domain.最終購入からの期間;
import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.商品コードの一覧;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.案内可の顧客;
import com.example.salesmanagement.shared.案内可の顧客の集まり;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.監査の記録;
import com.example.salesmanagement.shared.購買の実績;
import com.example.salesmanagement.shared.購買の実績の集まり;
import com.example.salesmanagement.shared.顧客番号;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class 宛名一覧の出力Test {

    private final List<String> 監査 = new ArrayList<>();

    @Test
    void 除外を除いて_氏名と電話番号の宛名を作る() {
        宛名一覧の出力 出力 = 出力(顧客(1, "09011112222"), 顧客(2, "0312345678"), 顧客(3, "08033334444"));

        宛名一覧 宛名 = 出力.出力する(条件(), List.of(番号(2)));

        assertThat(宛名.宛名()).containsExactly(new 宛名("氏名1", "09011112222"), new 宛名("氏名3", "08033334444"));
        assertThat(宛名.件数()).isEqualTo(2);
    }

    @Test
    void 電話番号がない顧客は_氏名だけの宛名になる() {
        宛名一覧の出力 出力 = 出力(顧客(1, null));

        宛名一覧 宛名 = 出力.出力する(条件(), List.of());

        assertThat(宛名.宛名()).containsExactly(new 宛名("氏名1", ""));
    }

    @Test
    void 対象がないときは_空の宛名一覧() {
        宛名一覧の出力 出力 = 出力();

        assertThat(出力.出力する(条件(), List.of()).件数()).isZero();
    }

    @Test
    void 全員を除外すると_0件() {
        宛名一覧の出力 出力 = 出力(顧客(1, null), 顧客(2, null));

        assertThat(出力.出力する(条件(), List.of(番号(1), 番号(2))).件数()).isZero();
    }

    @Test
    void 条件に合う顧客が500人ちょうどなら_作れる() {
        宛名一覧の出力 出力 = 出力(IntStream.rangeClosed(1, 500).mapToObj(n -> 顧客(n, null)).toArray(案内可の顧客[]::new));

        assertThat(出力.出力する(条件(), List.of()).件数()).isEqualTo(500);
    }

    @Test
    void 条件に合う顧客が501人なら_作らずに_条件を絞るよう断る() {
        宛名一覧の出力 出力 = 出力(IntStream.rangeClosed(1, 501).mapToObj(n -> 顧客(n, null)).toArray(案内可の顧客[]::new));

        var 条件 = 条件();
        var 除外 = List.of(番号(1));

        assertThatThrownBy(() -> 出力.出力する(条件, 除外))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("501").hasMessageContaining("絞って");
        assertThat(監査).isEmpty();
    }

    @Test
    void 差し替えた上限を超えると_その上限を伝えて断る() {
        宛名一覧の出力 出力 = 上限つきの出力(2, 顧客(1, null), 顧客(2, null), 顧客(3, null));

        var 条件 = 条件();
        var 除外 = List.<顧客番号>of();

        assertThatThrownBy(() -> 出力.出力する(条件, 除外))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("2 件までです");
    }
    @Test
    void 出力したことと件数だけを_監査に残す() {
        宛名一覧の出力 出力 = 出力(顧客(1, "09011112222"), 顧客(2, "0312345678"));

        出力.出力する(条件(), List.of(番号(2)));

        assertThat(監査).containsExactly("閲覧/案内宛名/-/宛名一覧を出力（1 件）");
        assertThat(String.join(" ", 監査)).doesNotContain("氏名").doesNotContain("0901").doesNotContain("CST");
    }

    private 宛名一覧の出力 出力(案内可の顧客... 対象) {
        return 上限つきの出力(案内対象の抽出.既定の一覧の上限, 対象);
    }

    private 宛名一覧の出力 上限つきの出力(int 上限, 案内可の顧客... 対象) {
        List<購買の実績> 実績 = new ArrayList<>();
        for (案内可の顧客 顧客 : 対象) {
            実績.add(new 購買の実績(顧客.顧客番号(), LocalDate.of(2030, 3, 1), 1));
        }
        案内対象の抽出 抽出 = new 案内対象の抽出(
                new 購買の候補(分類 -> new 商品コードの一覧(List.of()), 条件 -> new 購買の実績の集まり(実績),
                        Clock.fixed(Instant.parse("2030-04-01T03:00:00Z"), ZoneId.of("Asia/Tokyo"))),
                候補 -> new 案内可の顧客の集まり(List.of(対象)),
                (操作, 対象の表, 備考) -> { }, 上限);
        監査の記録 記録 = (操作, 対象の表, 備考) -> 監査.add(操作 + "/" + 対象の表.テーブル名() + "/" + 対象の表.レコードID() + "/" + 備考);
        return new 宛名一覧の出力(抽出, 記録);
    }

    private static 案内抽出条件 条件() {
        return 案内抽出条件.of(null, 最終購入からの期間.以内(30), ギフト実績の指定.問わない, 来店回数の範囲.なし());
    }

    private static 案内可の顧客 顧客(int n, String 電話) {
        return new 案内可の顧客(番号(n), "氏名" + n, 電話);
    }

    private static 顧客番号 番号(int n) {
        return new 顧客番号("CST%06d".formatted(n));
    }
}
