package com.example.productionmanagement.shipping.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.productionmanagement.master.domain.製品コード;
import com.example.productionmanagement.sales.domain.受注明細番号;
import com.example.productionmanagement.sales.domain.受注番号;
import com.example.productionmanagement.shared.業務ルール違反;
import com.example.productionmanagement.shared.確定要求ID;
import com.example.productionmanagement.shared.登録済み;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 納品実績を登録する条件（US-31、ドメインモデル 8.5）。 */
class 納品実績Test {

    private static final LocalDate 今日 = LocalDate.of(2027, 2, 26);
    private static final 確定要求ID 要求 = new 確定要求ID(UUID.randomUUID());
    private static final 出荷番号 番号 = new 出荷番号("SH-202702-0001");
    private static final 受注明細番号 受注明細 = new 受注明細番号(new 受注番号("SO-1"), 1);

    @Test
    void 出荷を指示した分を_今日までの日付で納品できる() {
        納品実績 実績 = new 納品実績(今日.minusDays(1), 今日, 要求);

        出荷 対象 = 出荷(出荷状態.出荷指示);

        assertThat(対象.納品する(実績, 今日)).isEqualTo(new 納品(番号, 対象.そろえる(実績)));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            2027-02-27 | 2027-02-27 | 出荷日と納品日には、今日までの日付を入力してください
            2027-02-26 | 2027-02-27 | 出荷日と納品日には、今日までの日付を入力してください
            2027-02-26 | 2027-02-25 | 納品日には、出荷日以後の日付を入力してください
            """)
    void 未来の日や_出荷より前の納品は受け付けない(LocalDate 出荷日, LocalDate 納品日, String 理由) {
        出荷 出荷 = 出荷(出荷状態.出荷指示);
        納品実績 実績 = new 納品実績(出荷日, 納品日, 要求);

        assertThatThrownBy(() -> 出荷.納品する(実績, 今日)).isInstanceOf(業務ルール違反.class).hasMessage(理由);
    }

    @Test
    void 納品済の出荷は_もう一度納品できない() {
        出荷 出荷 = 出荷(出荷状態.納品済);
        納品実績 実績 = new 納品実績(今日, 今日, 要求);

        assertThatThrownBy(() -> 出荷.納品する(実績, 今日)).isInstanceOf(登録済み.class)
                .hasMessage("この出荷は、すでに納品実績を登録しています");
    }

    @ParameterizedTest
    @CsvSource(nullValues = "なし", textBlock = """
            2027-02-26, false
            2027-02-27, true
            なし, false
            """)
    void 納品日が納期を過ぎていれば_納期遅延になる(LocalDate 納品日, boolean 遅延) {
        出荷待ち 対象 = new 出荷待ち(受注明細, new 製品コード("PROD-0001"), 100, LocalDate.of(2027, 2, 26),
                new 届け先("C001", 1, "卸売 A 社", "倉庫", 納品リードタイム.読む(null)));

        出荷の状況 状況 = new 出荷の状況(番号, new 出荷待ち一覧(List.of(対象)), 今日, 納品日, 納品日, 出荷状態.出荷指示, new 納品数量一覧(List.of()), "");

        assertThat(状況.納期に遅れた()).isEqualTo(遅延);
        assertThat(状況.納品した()).isEqualTo(納品日 != null);
    }

    private static 出荷 出荷(出荷状態 状態) {
        return new 出荷(番号, new 出荷する受注明細(List.of(受注明細)), 今日, 要求, new 出荷明細一覧(List.of()), 状態);
    }
}
