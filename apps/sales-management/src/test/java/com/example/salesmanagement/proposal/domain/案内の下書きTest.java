package com.example.salesmanagement.proposal.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.ギフト実績の指定;
import com.example.salesmanagement.shared.来店回数の範囲;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.顧客番号;
import java.util.List;
import org.junit.jupiter.api.Test;

class 案内の下書きTest {

    @Test
    void 件名は_1文字から100文字まで() {
        assertThat(new 案内の件名("あ").値()).isEqualTo("あ");
        assertThat(new 案内の件名("あ".repeat(100)).値()).hasSize(100);
        String 長すぎる = "あ".repeat(101);
        assertThatThrownBy(() -> new 案内の件名(長すぎる))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("100 文字");
    }

    @Test
    void 件名は_空と空白だけを断る() {
        assertThatThrownBy(() -> new 案内の件名("")).isInstanceOf(業務ルール違反.class).hasMessageContaining("件名");
        assertThatThrownBy(() -> new 案内の件名("  　")).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> new 案内の件名(null)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 本文は_1文字から2000文字まで() {
        assertThat(new 案内の本文("あ").値()).isEqualTo("あ");
        assertThat(new 案内の本文("あ".repeat(2_000)).値()).hasSize(2_000);
        String 長すぎる = "あ".repeat(2_001);
        assertThatThrownBy(() -> new 案内の本文(長すぎる))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("2000 文字");
    }

    @Test
    void 本文は_空と空白だけを断る() {
        assertThatThrownBy(() -> new 案内の本文("")).isInstanceOf(業務ルール違反.class).hasMessageContaining("本文");
        assertThatThrownBy(() -> new 案内の本文(" \n ")).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> new 案内の本文(null)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 本文の改行は残す() {
        assertThat(new 案内の本文("1 行目\n2 行目").値()).isEqualTo("1 行目\n2 行目");
    }

    @Test
    void 除外は_同じ顧客を重ねない() {
        除外した顧客の一覧 除外 = new 除外した顧客の一覧(List.of(new 顧客番号("CST000001"), new 顧客番号("CST000001")));

        assertThat(除外.件数()).isEqualTo(1);
        assertThat(除外.含む(new 顧客番号("CST000001"))).isTrue();
        assertThat(除外.含む(new 顧客番号("CST000002"))).isFalse();
    }

    @Test
    void 除外なしの下書きを作れる() {
        案内の下書き 下書き = 案内の下書き.新しく(条件(), new 案内の件名("春のご案内"), new 案内の本文("本文"), 除外した顧客の一覧.なし());

        assertThat(下書き.番号().値()).isNotBlank();
        assertThat(下書き.除外().件数()).isZero();
    }

    @Test
    void 新しい下書きごとに_番号が変わる() {
        案内の下書き 一つ目 = 案内の下書き.新しく(条件(), new 案内の件名("a"), new 案内の本文("b"), 除外した顧客の一覧.なし());
        案内の下書き 二つ目 = 案内の下書き.新しく(条件(), new 案内の件名("a"), new 案内の本文("b"), 除外した顧客の一覧.なし());

        assertThat(一つ目.番号()).isNotEqualTo(二つ目.番号());
    }

    @Test
    void 直すと_番号と条件はそのままで_件名と本文と除外が変わる() {
        案内の下書き 元 = 案内の下書き.新しく(条件(), new 案内の件名("a"), new 案内の本文("b"), 除外した顧客の一覧.なし());

        案内の下書き 直した = 元.直す(new 案内の件名("c"), new 案内の本文("d"),
                new 除外した顧客の一覧(List.of(new 顧客番号("CST000009"))));

        assertThat(直した.番号()).isEqualTo(元.番号());
        assertThat(直した.条件()).isEqualTo(元.条件());
        assertThat(直した.件名().値()).isEqualTo("c");
        assertThat(直した.除外().件数()).isEqualTo(1);
    }

    @Test
    void 番号は_空を断る() {
        assertThatThrownBy(() -> new 案内下書き番号(" ")).isInstanceOf(業務ルール違反.class);
    }

    private static 案内抽出条件 条件() {
        return 案内抽出条件.of("PROC", 最終購入からの期間.以内(30), ギフト実績の指定.問わない, 来店回数の範囲.なし());
    }
}
