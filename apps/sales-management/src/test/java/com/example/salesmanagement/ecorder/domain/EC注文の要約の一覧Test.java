package com.example.salesmanagement.ecorder.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class EC注文の要約の一覧Test {

    private static EC注文の要約 要約(String 番号, EC注文の状態 状態) {
        return new EC注文の要約(new EC注文番号(番号), LocalDateTime.parse("2030-04-01T09:00:00"), 状態, 1);
    }

    @Test
    void 状態で絞ると_その状態の注文だけが_元の並びで残る() {
        EC注文の要約の一覧 一覧 = new EC注文の要約の一覧(List.of(
                要約("A", EC注文の状態.保留), 要約("B", EC注文の状態.取込済), 要約("C", EC注文の状態.顧客確定),
                要約("D", EC注文の状態.取込済)));

        assertThat(一覧.絞る(EC注文の状態.取込済).要約().map(要 -> 要.番号().値())).containsExactly("B", "D");
        assertThat(一覧.絞る(EC注文の状態.キャンセル).空か()).isTrue();
    }
}
