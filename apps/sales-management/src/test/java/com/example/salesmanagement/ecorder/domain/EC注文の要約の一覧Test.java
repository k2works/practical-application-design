package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class EC注文の要約の一覧Test {

    private static EC注文の要約 要約(String 番号, EC注文の状態 状態, boolean 顧客を結んだ) {
        return new EC注文の要約(new EC注文番号(番号), LocalDateTime.parse("2030-04-01T09:00:00"), 状態, 1, 顧客を結んだ);
    }

    @Test
    void 統合待ちは_取込済で顧客を結んでいない注文_統合済みは_顧客を結んだキャンセル前の注文() {
        EC注文の要約の一覧 一覧 = new EC注文の要約の一覧(List.of(
                要約("A", EC注文の状態.保留, false), 要約("B", EC注文の状態.取込済, false), 要約("C", EC注文の状態.取込済, true),
                要約("D", EC注文の状態.取込済, false), 要約("E", EC注文の状態.キャンセル, true)));

        assertThat(一覧.統合待ち().要約().map(要 -> 要.番号().値())).containsExactly("B", "D");
        assertThat(一覧.統合済み().要約().map(要 -> 要.番号().値())).containsExactly("C");
    }

    @Test
    void 引当の対象は_顧客を結んだ取込済か引当待ちの注文だけ() {
        EC注文の要約の一覧 一覧 = new EC注文の要約の一覧(List.of(
                要約("A", EC注文の状態.取込済, false), 要約("B", EC注文の状態.取込済, true),
                要約("C", EC注文の状態.引当待ち, true), 要約("D", EC注文の状態.引当待ち, false),
                要約("E", EC注文の状態.引当済, true), 要約("F", EC注文の状態.保留, true)));

        assertThat(一覧.引当の対象().要約().map(要 -> 要.番号().値())).containsExactly("B", "C");
    }

    @Test
    void 状態で絞ると_その状態の注文だけが_元の並びで残る() {
        EC注文の要約の一覧 一覧 = new EC注文の要約の一覧(List.of(
                要約("A", EC注文の状態.保留, false), 要約("B", EC注文の状態.取込済, false),
                要約("D", EC注文の状態.取込済, true)));

        assertThat(一覧.絞る(EC注文の状態.取込済).要約().map(要 -> 要.番号().値())).containsExactly("B", "D");
        assertThat(一覧.絞る(EC注文の状態.キャンセル).空か()).isTrue();
    }
}
