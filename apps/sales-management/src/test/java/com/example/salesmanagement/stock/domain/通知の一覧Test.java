package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.商品コード;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 通知の一覧（US-35）。未読の件数を数える。 */
class 通知の一覧Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Test
    void 未読の件数は_既読でない通知の数() {
        通知の一覧 一覧 = new 通知の一覧(List.of(行(1, true), 行(2, false), 行(3, false)));

        assertThat(一覧.未読の件数()).isEqualTo(2);
    }

    @Test
    void 通知が無ければ未読は0() {
        assertThat(new 通知の一覧(List.of()).未読の件数()).isZero();
    }

    private static 通知の行 行(long id, boolean 既読) {
        return new 通知の行(id, new ロットの鍵(new 商品コード("PD000001"), new ロット番号("LOT-" + id)),
                new 保管場所("FACTORY-COLD"), 期限の状態.期限間近, 今日, new 期限(今日.plusDays(1)), 5, 既読);
    }
}
