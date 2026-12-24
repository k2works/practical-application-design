package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class 棚卸Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final ロット番号 ロットA = new ロット番号("LOT-A");
    private static final ロット番号 ロットB = new ロット番号("LOT-B");
    private static final ロット番号 期限切れのロット = new ロット番号("LOT-OLD");

    private final 棚卸 棚卸 = com.example.salesmanagement.stock.domain.棚卸.開始する(
            new 棚卸番号("STOCKTAKE-0001"), new 保管場所("FACTORY-COLD"), 今日);

    @Test
    void 開始は_番号と保管場所と開始日を持つ() {
        assertThat(棚卸.番号().値()).isEqualTo("STOCKTAKE-0001");
        assertThat(棚卸.場所().コード()).isEqualTo("FACTORY-COLD");
        assertThat(棚卸.開始日()).isEqualTo(今日);
    }

    @Test
    void 実数が帳簿より少なければ_棚卸減_多ければ_棚卸増_同じなら調整しない() {
        棚卸の確定 確定 = 棚卸.確定する(帳簿(10, 8), 結果(数える(ロットA, 10, 7, 差異理由.破損), 数える(ロットB, 8, 8, null)), 今日);

        assertThat(確定.調整().調整()).singleElement().satisfies(調整 -> {
            assertThat(調整.ロット()).isEqualTo(ロットA);
            assertThat(調整.区分()).isEqualTo(移動区分.棚卸減);
            assertThat(調整.数量()).isEqualTo(3);
        });
        assertThat(確定.明細().明細()).extracting(明細 -> 明細.ロット().値() + ":" + 明細.帳簿数() + "→" + 明細.実数())
                .containsExactly("LOT-A:10→7", "LOT-B:8→8");
        assertThat(確定.明細().明細().get(1).差異理由()).as("差異 0 は、理由を持たない").isNull();
    }

    @Test
    void 実数が多ければ_棚卸増() {
        棚卸の確定 確定 = 棚卸.確定する(帳簿(10), 結果(数える(ロットA, 10, 12, 差異理由.数え違い)), 今日);

        assertThat(確定.調整().調整()).singleElement().satisfies(調整 -> {
            assertThat(調整.区分()).isEqualTo(移動区分.棚卸増);
            assertThat(調整.数量()).isEqualTo(2);
        });
    }

    @Test
    void 実数が空や負なら断る() {
        assertThatThrownBy(() -> 棚卸.確定する(帳簿(10), 結果(数える(ロットA, 10, null, null)), 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("実数");
        assertThatThrownBy(() -> 棚卸.確定する(帳簿(10), 結果(数える(ロットA, 10, -1, 差異理由.数え違い)), 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("0 以上");
    }

    @Test
    void 数え忘れのロットや_帳簿にないロットは断る() {
        assertThatThrownBy(() -> 棚卸.確定する(帳簿(10, 8), 結果(数える(ロットA, 10, 10, null)), 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("LOT-B");
        assertThatThrownBy(() -> 棚卸.確定する(帳簿(10), 結果(数える(new ロット番号("LOT-X"), 10, 10, null)), 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("LOT-X");
    }

    @Test
    void 差異があるのに理由がなければ断り_その他は備考を求める() {
        assertThatThrownBy(() -> 棚卸.確定する(帳簿(10), 結果(数える(ロットA, 10, 9, null)), 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("理由");
        assertThatThrownBy(() -> 棚卸.確定する(帳簿(10), 結果(数える(ロットA, 10, 9, 差異理由.その他)), 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("備考");
        棚卸の確定 確定 = 棚卸.確定する(
                帳簿(10), 結果(new 数えた結果(ロットA, 10, 9, 差異理由.その他, "出荷前の抜き取り", false)), 今日);
        assertThat(確定.明細().明細().get(0).備考()).isEqualTo("出荷前の抜き取り");
    }

    @Test
    void 備考は200字まで() {
        String 長い備考 = "あ".repeat(201);
        assertThatThrownBy(() -> 棚卸.確定する(
                帳簿(10), 結果(new 数えた結果(ロットA, 10, 9, 差異理由.その他, 長い備考, false)), 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("200");
    }

    @Test
    void 開始後に帳簿が動いたロットは_現在の残数を示して断る() {
        assertThatThrownBy(() -> 棚卸.確定する(帳簿(8), 結果(数える(ロットA, 10, 10, null)), 今日))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("LOT-A").hasMessageContaining("8");
    }

    @Test
    void 期限切れのロットは廃棄でき_全量を廃棄として追記する() {
        帳簿の一覧 帳簿 = new 帳簿の一覧(List.of(new 帳簿の行(期限切れのロット, new 期限(今日.minusDays(1)), 6)));

        棚卸の確定 確定 = 棚卸.確定する(帳簿, 結果(new 数えた結果(期限切れのロット, 6, null, null, null, true)), 今日);

        assertThat(確定.調整().調整()).singleElement().satisfies(調整 -> {
            assertThat(調整.区分()).isEqualTo(移動区分.廃棄);
            assertThat(調整.数量()).isEqualTo(6);
        });
        assertThat(確定.明細().明細().get(0).実数()).as("廃棄したあとの実数は 0").isEqualTo(0);
        assertThat(確定.明細().明細().get(0).廃棄()).isTrue();
    }

    @Test
    void 期限が切れていないロットは廃棄にできない() {
        assertThatThrownBy(() -> 棚卸.確定する(帳簿(10), 結果(new 数えた結果(ロットA, 10, null, null, null, true)), 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("廃棄");
    }

    @Test
    void 期限が今日のロットは_まだ廃棄にできない() {
        帳簿の一覧 帳簿 = new 帳簿の一覧(List.of(new 帳簿の行(ロットA, new 期限(今日), 3)));
        assertThatThrownBy(() -> 棚卸.確定する(帳簿, 結果(new 数えた結果(ロットA, 3, null, null, null, true)), 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("廃棄");
    }

    private static 帳簿の一覧 帳簿(int... 残数) {
        ロット番号[] ロット = {ロットA, ロットB};
        return new 帳簿の一覧(java.util.stream.IntStream.range(0, 残数.length)
                .mapToObj(i -> new 帳簿の行(ロット[i], new 期限(今日.plusDays(10 + i)), 残数[i])).toList());
    }

    private static 数えた結果の一覧 結果(数えた結果... 結果) {
        return new 数えた結果の一覧(List.of(結果));
    }

    private static 数えた結果 数える(ロット番号 ロット, int 見た帳簿数, Integer 実数, 差異理由 理由) {
        return new 数えた結果(ロット, 見た帳簿数, 実数, 理由, null, false);
    }
}
