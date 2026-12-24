package com.example.salesmanagement.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.product.domain.温度帯;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class 入荷Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);
    private static final 期限 期限内 = new 期限(LocalDate.of(2030, 4, 10));

    @ParameterizedTest
    @CsvSource({"10, 10, 受領", "10, 6, 一部受領", "10, 0, 不受領"})
    void 受入数量で受領区分が決まる(int 入荷, int 受入, 受領区分 期待) {
        assertThat(受領の判定.判定する(入荷, 受入, 期限内, 今日)).isEqualTo(期待);
    }

    @Test
    void 入荷数量を超える受入は拒否する() {
        assertThatThrownBy(() -> 受領の判定.判定する(10, 11, 期限内, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("入荷数量を超え");
    }

    @Test
    void 今日より前の期限は受領にできず_不受領にする案内を出す() {
        期限 切れ = new 期限(LocalDate.of(2030, 3, 31));

        assertThatThrownBy(() -> 受領の判定.判定する(10, 10, 切れ, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("不受領");
    }

    @Test
    void 不受領なら期限が無くても判定できる() {
        assertThat(受領の判定.判定する(10, 0, null, 今日)).isEqualTo(受領区分.不受領);
    }

    @Test
    void 受領のとき期限は必須() {
        assertThatThrownBy(() -> 受領の判定.判定する(10, 10, null, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("期限");
    }

    @Test
    void 期限は今日を含めて有効で_前日から切れる() {
        assertThat(new 期限(今日).切れている(今日)).isFalse();
        assertThat(new 期限(今日.minusDays(1)).切れている(今日)).isTrue();
    }

    @Test
    void 受領した入荷は_受入数量の在庫ロットを作る() {
        入荷 記録 = 入荷.受け付ける(new 入荷番号("N-1"),
                new 入荷の申込み("SUP-1", new 商品コード("P-1"), 今日, 10, 10, 期限内, null), 今日);

        在庫ロット ロット = 記録.在庫ロットにする(new ロット番号("LOT-1"), new 保管場所("COLD-1"), 温度帯.冷蔵).orElseThrow();

        assertThat(記録.受領区分()).isEqualTo(受領区分.受領);
        assertThat(ロット.ロット番号()).isEqualTo(new ロット番号("LOT-1"));
        assertThat(ロット.商品コード()).isEqualTo(new 商品コード("P-1"));
        assertThat(ロット.在庫区分()).isEqualTo(在庫区分.原料);
        assertThat(ロット.温度帯()).isEqualTo(温度帯.冷蔵);
        assertThat(ロット.期限()).isEqualTo(期限内);
        assertThat(ロット.入庫数量()).isEqualTo(10);
    }

    @Test
    void 一部受領は_受け入れた数量だけの在庫ロットを作り_理由が要る() {
        var 理由なし = new 入荷の申込み("SUP-1", new 商品コード("P-1"), 今日, 10, 6, 期限内, " ");
        var 番号 = new 入荷番号("N-2");
        assertThatThrownBy(() -> 入荷.受け付ける(番号, 理由なし, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("理由");

        入荷 記録 = 入荷.受け付ける(new 入荷番号("N-2"),
                new 入荷の申込み("SUP-1", new 商品コード("P-1"), 今日, 10, 6, 期限内, "箱の破損"), 今日);

        assertThat(記録.在庫ロットにする(new ロット番号("LOT-2"), new 保管場所("COLD-1"), 温度帯.冷蔵)
                .orElseThrow().入庫数量())
                .isEqualTo(6);
    }

    @Test
    void 不受領も理由が要る() {
        var 理由なし = new 入荷の申込み("SUP-1", new 商品コード("P-1"), 今日, 10, 0, null, null);
        var 番号 = new 入荷番号("N-4");
        assertThatThrownBy(() -> 入荷.受け付ける(番号, 理由なし, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("理由");
    }

    @Test
    void 不受領はロットを作らない() {
        入荷 記録 = 入荷.受け付ける(new 入荷番号("N-3"),
                new 入荷の申込み("SUP-1", new 商品コード("P-1"), 今日, 10, 0, null, "期限切れ"), 今日);

        assertThat(記録.在庫ロットにする(new ロット番号("LOT-3"), new 保管場所("COLD-1"), 温度帯.冷蔵)).isEmpty();
    }

    @Test
    void ロット番号と保管場所は空にできない() {
        assertThatThrownBy(() -> new ロット番号(" ")).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> new 保管場所("")).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void ロット番号は30文字まで() {
        assertThat(new ロット番号("L".repeat(30)).値()).hasSize(30);
        String 長すぎる = "L".repeat(31);
        assertThatThrownBy(() -> new ロット番号(長すぎる))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("30");
    }

    @Test
    void 理由は200文字まで() {
        var 長い理由 = new 入荷の申込み("SUP-1", new 商品コード("P-1"), 今日, 10, 6, 期限内, "あ".repeat(201));
        var 番号 = new 入荷番号("N-5");
        assertThatThrownBy(() -> 入荷.受け付ける(番号, 長い理由, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("200");
    }

    @Test
    void 不受領の入荷は期限を持たない() {
        入荷 記録 = 入荷.受け付ける(new 入荷番号("N-6"),
                new 入荷の申込み("SUP-1", new 商品コード("P-1"), 今日, 10, 0, 期限内, "期限切れ"), 今日);

        assertThat(記録.期限()).isNull();
    }}
