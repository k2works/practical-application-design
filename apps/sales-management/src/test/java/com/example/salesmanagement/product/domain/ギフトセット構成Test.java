package com.example.salesmanagement.product.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.salesmanagement.shared.円未満の丸め方;
import com.example.salesmanagement.shared.商品コード;
import com.example.salesmanagement.shared.業務ルール違反;
import com.example.salesmanagement.shared.税区分;
import com.example.salesmanagement.shared.税率区分;
import com.example.salesmanagement.shared.販売単位;
import com.example.salesmanagement.shared.販路;
import com.example.salesmanagement.shared.金額;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ギフトセット構成Test {

    private static final LocalDate 今日 = LocalDate.of(2027, 11, 4);

    @ParameterizedTest
    @CsvSource({"冷蔵, 冷蔵, 冷蔵", "冷蔵, 冷凍, 冷凍", "冷凍, 冷蔵, 冷凍", "常温, 冷蔵, 冷蔵", "常温, 常温, 常温"})
    void 温度帯は厳しい方を選ぶ(温度帯 左, 温度帯 右, 温度帯 結果) {
        assertThat(左.厳しい方(右)).isEqualTo(結果);
    }

    @Test
    void 冷蔵と冷凍が混在する構成の温度帯は冷凍() {
        構成の候補 候補 = new 構成の候補(List.of(
                選択("PD1", 商品区分.加工品, 温度帯.冷蔵, 2), 選択("PD2", 商品区分.半調理品, 温度帯.冷凍, 1)));

        assertThat(候補.温度帯を決める()).isEqualTo(温度帯.冷凍);
        assertThat(候補.構成(1).内訳().明細())
                .containsExactly(new 構成明細(new 商品コード("PD1"), 2), new 構成明細(new 商品コード("PD2"), 1));
    }

    @Test
    void 構成が空だと作れない() {
        List<構成の選択> 空 = List.of();

        assertThatThrownBy(() -> new 構成の候補(空))
                .isInstanceOf(業務ルール違反.class).hasMessage("構成商品を 1 つ以上選んでください");
    }

    @ParameterizedTest
    @CsvSource({"食肉, 冷蔵", "総菜, 常温", "ギフトセット, 冷蔵"})
    void 加工品と半調理品でない商品は構成にできない(商品区分 区分, 温度帯 温度) {
        商品 商品 = 商品("PD1", 区分, 温度);

        assertThatThrownBy(() -> 商品.構成に入れる(1, 今日))
                .isInstanceOf(業務ルール違反.class).hasMessage(区分 + "は構成商品にできません。加工品か半調理品を選んでください");
    }

    @Test
    void 販売終了した商品は終了日の翌日から構成にできない() {
        商品 終了 = 商品("PD1", 商品区分.加工品, 温度帯.冷蔵).販売終了にする(今日, 今日);

        assertThat(終了.構成に入れる(1, 今日).温度帯()).isEqualTo(温度帯.冷蔵);
        LocalDate 翌日 = 今日.plusDays(1);
        assertThatThrownBy(() -> 終了.構成に入れる(1, 翌日))
                .isInstanceOf(業務ルール違反.class).hasMessage("品PD1は販売終了しているため、構成商品にできません");
    }

    @ParameterizedTest
    @CsvSource({"0", "-1", "1000"})
    void 数量は1以上999以下(int 数量) {
        商品コード コード = new 商品コード("PD1");

        assertThatThrownBy(() -> new 構成明細(コード, 数量))
                .isInstanceOf(業務ルール違反.class).hasMessage("数量は 1 以上 999 以下の整数で入力してください");
    }

    @Test
    void ギフトセットの温度帯は更新で変えられない() {
        商品 ギフト = 商品("PD9", 商品区分.ギフトセット, 温度帯.冷蔵);
        商品名 名称 = ギフト.内容().名称();
        規格と原価 なし = 規格と原価.なし();

        assertThat(ギフト.更新する(名称, なし, 温度帯.冷蔵).内容().扱い().温度帯()).isEqualTo(温度帯.冷蔵);
        assertThatThrownBy(() -> 冷凍に変える(ギフト))
                .isInstanceOf(業務ルール違反.class).hasMessage("温度帯は構成商品から決まります");
    }

    private static void 冷凍に変える(商品 ギフト) {
        assertThat(ギフト.更新する(ギフト.内容().名称(), 規格と原価.なし(), 温度帯.冷凍)).isNull();
    }

    private static 構成の選択 選択(String コード, 商品区分 区分, 温度帯 温度, int 数量) {
        return 商品(コード, 区分, 温度).構成に入れる(数量, 今日);
    }

    private static 商品 商品(String コード, 商品区分 区分, 温度帯 温度) {
        商品の内容 内容 = new 商品の内容(
                new 商品名("品" + コード, "しな"),
                new 取扱区分(区分, 販売単位.個数売り, 温度),
                new 税の扱い(税区分.外税, 税率区分.軽減税率, 円未満の丸め方.切り捨て));
        return new 商品(new 商品コード(コード), 内容,
                new 販売条件の履歴(new 販路別販売条件(販路.直営小売, new 単価(new 金額(500)), 今日)));
    }

    @Test
    void 同じ商品を2行に分けては詰められない() {
        List<構成明細> 二行 = List.of(
                new 構成明細(new 商品コード("PD000001"), 1), new 構成明細(new 商品コード("PD000001"), 2));

        assertThatThrownBy(() -> new 構成明細の一覧(二行))
                .isInstanceOf(業務ルール違反.class).hasMessage("同じ商品は 1 行にまとめてください");
    }
}
