package com.example.salesmanagement.sales.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.shared.商品コード;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** 期間の集計。区分別・商品別の金額は、合計と一致する。商品別は、多いときに上位へ絞り、残りをまとめる。 */
class 売上の集計Test {

    private static final 集計期間 期間 = 集計期間.日(LocalDate.of(2030, 4, 1));

    @Test
    void 区分別は区分と単位ごとに数量と金額を足し_金額の大きい順に並ぶ() {
        商品別の売上 商品別 = 商品別(
                商品("PD1", "サーロイン", "食肉/g", "300", 4_000),
                商品("PD2", "ヒレ", "食肉/g", "200", 5_000),
                商品("PD3", "ハム", "加工品/個", "2", 1_600));

        List<区分の売上> 区分別 = 売上の集計.区分別(商品別).stream().toList();

        assertThat(区分別).extracting(区分の売上::区分).containsExactly("食肉", "加工品");
        assertThat(区分別.get(0).金額()).isEqualTo(9_000);
        assertThat(区分別.get(0).数量()).isEqualByComparingTo("500");
        assertThat(区分別.get(0).単位()).isEqualTo("g");
    }

    @Test
    void 同じ区分でも単位が違えば別の行にする() {
        商品別の売上 商品別 = 商品別(
                商品("PD1", "サーロイン", "食肉/g", "300", 4_000),
                商品("PD2", "ローストビーフ", "食肉/個", "2", 1_000));

        assertThat(売上の集計.区分別(商品別).件数()).isEqualTo(2);
    }

    @Test
    void 商品別は金額の大きい順に並べる() {
        商品別の売上 商品別 = 商品別(
                商品("PD1", "A", "食肉/g", "1", 100),
                商品("PD2", "B", "食肉/g", "1", 300),
                商品("PD3", "C", "食肉/g", "1", 200));

        assertThat(商品別.金額の大きい順().stream().map(商品の売上::商品名)).containsExactly("B", "C", "A");
    }

    @Test
    void 上限ちょうどの件数は絞らない() {
        商品別の売上 商品別 = 多くの商品(売上の集計.商品別の上限);

        商品別の売上 絞った = 商品別.上位に絞る(売上の集計.商品別の上限);

        assertThat(絞った.件数()).isEqualTo(売上の集計.商品別の上限);
        assertThat(絞った.stream().noneMatch(商品の売上::その他)).isTrue();
    }

    @Test
    void 上限を1件でも越えたら_残りを1行にまとめて金額の合計を保つ() {
        商品別の売上 商品別 = 多くの商品(売上の集計.商品別の上限 + 1);

        商品別の売上 絞った = 商品別.上位に絞る(売上の集計.商品別の上限);

        assertThat(絞った.件数()).isEqualTo(売上の集計.商品別の上限 + 1);
        商品の売上 その他 = 絞った.stream().filter(商品の売上::その他).findFirst().orElseThrow();
        assertThat(その他.商品名()).isEqualTo("その他");
        assertThat(その他.数量()).isNull();
        assertThat(絞った.金額の合計()).isEqualTo(商品別.金額の合計());
    }

    @Test
    void 明細の合計が売上の合計と同じなら一致している() {
        売上の集計 集計 = new 売上の集計(期間, 3_000, 2_000, 商品別(商品("PD1", "A", "食肉/g", "1", 3_000)));

        assertThat(集計.一致している()).isTrue();
        assertThat(集計.前期比().割合()).contains(new java.math.BigDecimal("50.0"));
    }

    @Test
    void 明細の合計が売上の合計と違えば一致していない() {
        売上の集計 集計 = new 売上の集計(期間, 3_000, 0, 商品別(商品("PD1", "A", "食肉/g", "1", 2_900)));

        assertThat(集計.一致している()).isFalse();
    }

    private static 商品別の売上 多くの商品(int 件数) {
        return new 商品別の売上(IntStream.rangeClosed(1, 件数)
                .mapToObj(i -> 商品("PD" + i, "商品" + i, "加工品/個", "1", 1_000L + i))
                .toList());
    }

    private static 商品別の売上 商品別(商品の売上... 商品) {
        return new 商品別の売上(List.of(商品));
    }

    /** 区分と単位は「食肉/g」の形で渡す。 */
    private static 商品の売上 商品(String コード, String 名称, String 区分と単位, String 数量, long 金額) {
        String[] 区分と単位の対 = 区分と単位.split("/");
        return new 商品の売上(new 商品コード(コード), 名称, 区分と単位の対[0], 区分と単位の対[1], new BigDecimal(数量), 金額);
    }
}
