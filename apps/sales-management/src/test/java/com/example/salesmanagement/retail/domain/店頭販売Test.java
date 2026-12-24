package com.example.salesmanagement.retail.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.example.salesmanagement.product.domain.単価;
import com.example.salesmanagement.sales.domain.売上;
import com.example.salesmanagement.sales.domain.売上明細;
import com.example.salesmanagement.sales.domain.発生元の伝票;
import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import com.example.salesmanagement.shared.顧客番号;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class 店頭販売Test {

    private static final LocalDateTime 販売日時 = LocalDateTime.of(2027, 2, 8, 10, 0);

    @Test
    void 外税は金額に税を足した額が税込になる() {
        販売明細 明細 = 明細(税区分.外税, "0.08", 2, 1200);

        assertThat(明細.金額()).isEqualTo(new 金額(2400));
        assertThat(明細.消費税額()).isEqualTo(new 金額(192));
        assertThat(明細.税込金額()).isEqualTo(new 金額(2592));
    }

    @ParameterizedTest
    @CsvSource({"内税, 1080, 80, 1080", "非課税, 1080, 0, 1080", "外税, 119, 9, 128"})
    void 税区分で税と税込が決まる(税区分 区分, long 単価, long 税, long 税込) {
        販売明細 明細 = 明細(区分, "0.08", 1, 単価);

        assertThat(明細.消費税額()).isEqualTo(new 金額(税));
        assertThat(明細.税込金額()).isEqualTo(new 金額(税込));
    }

    @ParameterizedTest
    @CsvSource({
        "外税, 2455, 2274, 181", "外税, 1080, 1000, 80", "内税, 1080, 1080, 80", "非課税, 1080, 1080, 0"})
    void 紙の金額は税込の金額を正とし_現在の単価から計算し直さない(税区分 区分, long 紙の税込, long 本体, long 税) {
        販売明細 明細 = 明細(区分, "0.08", 3, 899).紙の金額にする(new 金額(紙の税込));

        assertThat(明細.税込金額()).isEqualTo(new 金額(紙の税込));
        assertThat(明細.金額()).isEqualTo(new 金額(本体));
        assertThat(明細.消費税額()).isEqualTo(new 金額(税));
    }

    @Test
    void 紙の金額は負やゼロにできない() {
        販売明細 明細 = 明細(税区分.外税, "0.08", 1, 100);

        金額 零 = new 金額(0);

        assertThatThrownBy(() -> {
            var _ = 明細.紙の金額にする(零);
        })
                .isInstanceOf(業務ルール違反.class).hasMessage("紙の金額は 1 円以上で入力してください");
    }

    @Test
    void 合計は明細の合計() {
        販売明細の集まり 集まり = new 販売明細の集まり(List.of(明細(税区分.外税, "0.08", 2, 1200), 明細(税区分.外税, "0.10", 1, 100)));

        assertThat(集まり.金額の合計()).isEqualTo(new 金額(2500));
        assertThat(集まり.消費税の合計()).isEqualTo(new 金額(202));
        assertThat(集まり.税込の合計()).isEqualTo(new 金額(2702));
    }

    @ParameterizedTest
    @CsvSource({
        "切り捨て, 2274, 181, 2455",
        "切り上げ, 2275, 182, 2457",
        "四捨五入, 2274, 182, 2456"
    })
    void 計量売りの253gは単価の100gあたりから丸め方どおりの金額になる(円未満の丸め方 丸め方, long 本体, long 税, long 税込) {
        販売明細 明細 = 計量の明細(丸め方, 253, 899);

        assertThat(明細.金額()).isEqualTo(new 金額(本体));
        assertThat(明細.消費税額()).isEqualTo(new 金額(税));
        assertThat(明細.税込金額()).isEqualTo(new 金額(税込));
    }

    @Test
    void 計量売りの売上の金額は販売の明細と同じで単価に重量を掛けない() {
        店頭販売 販売 = new 店頭販売(番号(), 販売の記録(), new 販売明細の集まり(List.of(計量の明細(円未満の丸め方.切り捨て, 253, 899))));

        売上 売上 = new 売上を起こす().店頭販売から(販売, new 店頭販売の記録先(10L, new 記録した明細(List.of(11L))));

        assertThat(売上.明細().金額の合計()).isEqualTo(new 金額(2274));
        assertThat(売上.明細().税込の合計()).isEqualTo(new 金額(2455));
    }

    @Test
    void 計量売りは1gから99999gまで() {
        assertThat(計量の明細(円未満の丸め方.切り捨て, 1, 899).金額()).isEqualTo(new 金額(8));
        assertThat(計量の明細(円未満の丸め方.切り捨て, 99_999, 899).個数()).isEqualTo(99_999);
        assertThatThrownBy(() -> 計量の明細(円未満の丸め方.切り捨て, 0, 899)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 計量の明細(円未満の丸め方.切り捨て, 100_000, 899))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("99999 g まで");
    }

    @Test
    void 個数売りは999個まで() {
        assertThatThrownBy(() -> 明細(税区分.外税, "0.08", 1000, 100))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("999 まで");
    }

    @Test
    void 個数は1以上() {
        assertThatThrownBy(() -> 明細(税区分.外税, "0.08", 0, 1200)).isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 明細が無い販売は確定できない() {
        店頭販売番号 番号 = 番号();
        販売の記録 記録 = 販売の記録();
        販売明細の集まり 明細なし = new 販売明細の集まり(List.of());

        assertThatThrownBy(() -> new 店頭販売(番号, 記録, 明細なし))
                .isInstanceOf(業務ルール違反.class)
                .hasMessage("商品を加えてください");
    }

    @Test
    void 確定した販売から直営小売の売上を起こす() {
        店頭販売 販売 = new 店頭販売(番号(), 販売の記録(), new 販売明細の集まり(List.of(明細(税区分.外税, "0.08", 2, 1200))));

        売上 売上 = new 売上を起こす().店頭販売から(販売, new 店頭販売の記録先(10L, new 記録した明細(List.of(11L, 12L))));

        assertThat(売上.伝票().販路()).isEqualTo(販路.直営小売);
        assertThat(売上.伝票().計上日()).isEqualTo(販売日時.toLocalDate());
        assertThat(売上.伝票().発生元()).isEqualTo(発生元の伝票.店頭販売(販売.番号().値()));
        assertThat(売上.明細().税込の合計()).isEqualTo(new 金額(2592));
    }

    @Test
    void 売上は販売の顧客を引き継ぎ_匿名なら空になる() {
        var 明細 = new 販売明細の集まり(List.of(明細(税区分.外税, "0.08", 1, 1000)));
        var 記録先 = new 店頭販売の記録先(10L, new 記録した明細(List.of(11L)));

        売上 顧客あり = new 売上を起こす().店頭販売から(
                new 店頭販売(番号(), 販売の記録(), 明細, new 会計の付帯(new 顧客番号("CST000001"), null)),
                記録先);
        売上 匿名 = new 売上を起こす().店頭販売から(new 店頭販売(番号(), 販売の記録(), 明細), 記録先);

        assertThat(顧客あり.伝票().顧客()).contains(new 顧客番号("CST000001"));
        assertThat(匿名.伝票().顧客()).isEmpty();
    }

    @Test
    void 明細ごとに税区分と税率と消費税額を引き継ぐ() {
        店頭販売 販売 = new 店頭販売(番号(), 販売の記録(), new 販売明細の集まり(
                List.of(明細(税区分.外税, "0.08", 2, 1200), 明細(税区分.内税, "0.08", 1, 1000))));

        売上 売上 = new 売上を起こす().店頭販売から(販売, new 店頭販売の記録先(10L, new 記録した明細(List.of(11L, 12L))));

        assertThat(売上.明細())
                .extracting(売上明細::行番号, 売上明細::税区分, 売上明細::消費税率, 売上明細::消費税額)
                .containsExactly(
                        tuple(1, 税区分.外税, new BigDecimal("0.08"), new 金額(192)),
                        tuple(2, 税区分.内税, new BigDecimal("0.08"), new 金額(74)));
    }

    private static 店頭販売番号 番号() {
        return new 店頭販売番号("TS-20270208-0001");
    }

    private static 販売の記録 販売の記録() {
        return new 販売の記録(UUID.randomUUID(), 販売日時, "EMP-002");
    }

    private static 販売明細 計量の明細(円未満の丸め方 丸め方, int 重量, long 百gあたりの単価) {
        return new 販売明細(
                new 販売する品(new 商品コード("PD000002"), "豚ロース", 販売単位.計量売り),
                new 値付け(new 単価(new 金額(百gあたりの単価)), 税区分.外税, new BigDecimal("0.08"), 丸め方),
                重量);
    }

    private static 販売明細 明細(税区分 区分, String 税率, int 個数, long 単価) {
        return new 販売明細(
                new 販売する品(new 商品コード("PD000001"), "ハム", 販売単位.個数売り),
                new 値付け(new 単価(new 金額(単価)), 区分, new BigDecimal(税率), 円未満の丸め方.切り捨て),
                個数);
    }
}
