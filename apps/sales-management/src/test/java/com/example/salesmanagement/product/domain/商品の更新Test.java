package com.example.salesmanagement.product.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** 商品の更新と販売終了（US-03）。区分と販売単位は変えない。 */
class 商品の更新Test {

    private static final LocalDate 今日 = LocalDate.of(2030, 4, 1);

    @Test
    void 名称と規格と原価と温度帯を更新できる() {
        商品 更新後 = 総菜以外の商品().更新する(
                new 商品名("熟成ボンレスハム 大", "じゅくせいぼんれすはむ"),
                new 規格と原価("200g", new 金額(500)),
                温度帯.冷凍);

        assertThat(更新後.内容().名称().名称()).isEqualTo("熟成ボンレスハム 大");
        assertThat(更新後.内容().規格と原価().規格()).isEqualTo("200g");
        assertThat(更新後.内容().規格と原価().原価()).isEqualTo(new 金額(500));
        assertThat(更新後.内容().扱い().温度帯()).isEqualTo(温度帯.冷凍);
    }

    @Test
    void 更新しても区分と販売単位と商品コードは変わらない() {
        商品 元 = 総菜以外の商品();

        商品 更新後 = 元.更新する(元.内容().名称(), 元.内容().規格と原価(), 温度帯.冷凍);

        assertThat(更新後.内容().扱い().区分()).isEqualTo(商品区分.加工品);
        assertThat(更新後.内容().扱い().販売単位()).isEqualTo(販売単位.個数売り);
        assertThat(更新後.商品コード()).isEqualTo(元.商品コード());
        assertThat(更新後.内容().税()).isEqualTo(元.内容().税());
    }

    @Test
    void 区分と整合しない温度帯には更新できない() {
        商品 総菜 = 商品(商品区分.総菜, 温度帯.常温);

        商品名 名称 = 総菜.内容().名称();
        規格と原価 規格 = 総菜.内容().規格と原価();

        assertThatThrownBy(() -> 更新結果(総菜, 名称, 規格, 温度帯.冷蔵))
                .isInstanceOf(業務ルール違反.class);
    }

    @Test
    void 販売終了日の翌日から店頭で販売できない() {
        商品 終了 = 総菜以外の商品().販売終了にする(今日.plusDays(10), 今日);

        assertThat(終了.店頭の単価(今日.plusDays(10))).isPresent();
        assertThat(終了.店頭の単価(今日.plusDays(11))).isEmpty();
        assertThat(終了.店頭の商品(今日.plusDays(11))).isEmpty();
    }

    @Test
    void 販売終了日は今日を含めて設定できる() {
        商品 終了 = 総菜以外の商品().販売終了にする(今日, 今日);

        assertThat(終了.店頭の単価(今日)).isPresent();
        assertThat(終了.店頭の単価(今日.plusDays(1))).isEmpty();
    }

    @Test
    void 過去の日付は販売終了日にできない() {
        商品 商品 = 総菜以外の商品();
        LocalDate 昨日 = 今日.minusDays(1);

        assertThatThrownBy(() -> 終了結果(商品, 昨日))
                .isInstanceOf(業務ルール違反.class)
                .hasMessageContaining("過去");
    }

    @Test
    void 販売終了日を設定していない商品は終わらない() {
        assertThat(総菜以外の商品().店頭の単価(今日.plusYears(20))).isPresent();
    }

    private static LocalDate 更新結果(商品 商品, 商品名 名称, 規格と原価 規格, 温度帯 温度) {
        return 商品.更新する(名称, 規格, 温度).販売終了日();
    }

    private static LocalDate 終了結果(商品 商品, LocalDate 終了日) {
        return 商品.販売終了にする(終了日, 今日).販売終了日();
    }

    private static 商品 総菜以外の商品() {
        return 商品(商品区分.加工品, 温度帯.冷蔵);
    }

    private static 商品 商品(商品区分 区分, 温度帯 温度) {
        商品の内容 内容 = new 商品の内容(
                new 商品名("熟成ボンレスハム", "じゅくせいぼんれすはむ"),
                new 取扱区分(区分, 販売単位.個数売り, 温度),
                new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て));
        return new 商品(
                new com.example.salesmanagement.shared.商品コード("PD000001"),
                内容,
                new 販売条件の履歴(new 販路別販売条件(com.example.salesmanagement.shared.販路.直営小売, new 単価(new 金額(1200)), 今日)));
    }
}
