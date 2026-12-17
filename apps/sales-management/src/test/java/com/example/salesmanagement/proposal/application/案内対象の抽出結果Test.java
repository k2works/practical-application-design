package com.example.salesmanagement.proposal.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.proposal.domain.抽出された顧客;
import com.example.salesmanagement.shared.顧客番号;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 除外として保存する顧客は、抽出の結果にいる顧客だけ（IT11 レビュー M9）。 */
class 案内対象の抽出結果Test {

    private static final LocalDate 日 = LocalDate.of(2030, 4, 1);

    private final 案内対象の抽出結果 結果 = new 案内対象の抽出結果(2, List.of(
            new 抽出された顧客(new 顧客番号("CST000001"), "見本 花子", 日, 1),
            new 抽出された顧客(new 顧客番号("CST000002"), "見本 太郎", 日, 2)));

    @Test
    void 指定した番号のうち_結果にいる顧客だけが除外に当たる() {
        assertThat(結果.除外に当たる顧客(List.of("CST000002", "CST999999")))
                .containsExactly(new 顧客番号("CST000002"));
    }

    @Test
    void 指定がなければ_除外に当たる顧客はいない() {
        assertThat(結果.除外に当たる顧客(List.of())).isEmpty();
    }

    @Test
    void 結果の順に返し_指定の順や重複に左右されない() {
        assertThat(結果.除外に当たる顧客(List.of("CST000002", "CST000001", "CST000002")))
                .containsExactly(new 顧客番号("CST000001"), new 顧客番号("CST000002"));
    }
}
