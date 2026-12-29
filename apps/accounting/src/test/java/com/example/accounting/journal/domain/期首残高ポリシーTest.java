package com.example.accounting.journal.domain;

import java.util.stream.IntStream;
import com.example.accounting.testsupport.仕訳の例;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.master.domain.取引先コード;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 期首残高に入れられる科目と、内訳の合計（US-06）。 */
final class 期首残高ポリシーTest {

    private final 期首残高ポリシー ポリシー = new 期首残高ポリシー(new 勘定科目の一覧(List.of(
            取引先が必須(科目("11410", "売掛金", 取引要素区分.資産)),
            科目("11100", "現金及び預金", 取引要素区分.資産),
            科目("31110", "資本金", 取引要素区分.純資産),
            科目("41110", "売上高", 取引要素区分.収益))));

    @Test
    void 取引先が多くても_200行を超える明細を持てる() {
        List<仕訳明細> 行の一覧 = IntStream.rangeClosed(1, 201)
                .mapToObj(番号 -> 仕訳の例.行(番号, 貸借区分.借方, "11410", 1, "99")).toList();

        assertThat(new 仕訳明細の集まり(行の一覧).値()).hasSize(201);
    }

    @Test
    void 貸借対照表の科目でなければ_行を示して断る() {
        仕訳明細の集まり 明細 = 明細(行(1, 貸借区分.借方, "11100", 100), 行(2, 貸借区分.貸方, "41110", 100));

        List<科目の残高> 残高なし = List.of();

        assertThatThrownBy(() -> ポリシー.確かめる(明細, 残高なし))
                .isInstanceOf(明細の誤り.class).hasMessageContaining("2 行目").hasMessageContaining("41110（売上高）");
    }

    @Test
    void 内訳の合計が残高と一致すれば通し_内訳のない科目は残高を求めない() {
        仕訳明細の集まり 明細 = 明細(内訳の行(1, 貸借区分.借方, 700), 内訳の行(2, 貸借区分.借方, 300),
                行(3, 貸借区分.貸方, "31110", 1_000));

        assertThatCode(() -> ポリシー.確かめる(明細, List.of(残高("11410", 貸借区分.借方, 1_000))))
                .doesNotThrowAnyException();
    }

    @Test
    void 内訳が残高より少なくても多くても_差額を示して断る() {
        仕訳明細の集まり 明細 = 明細(内訳の行(1, 貸借区分.借方, 700), 行(2, 貸借区分.貸方, "31110", 700));
        List<科目の残高> 多い残高 = List.of(残高("11410", 貸借区分.借方, 1_000));
        List<科目の残高> 少ない残高 = List.of(残高("11410", 貸借区分.借方, 600));

        assertThatThrownBy(() -> ポリシー.確かめる(明細, 多い残高)).hasMessageContaining("差額 300 円");
        assertThatThrownBy(() -> ポリシー.確かめる(明細, 少ない残高)).hasMessageContaining("差額 100 円");
    }

    @Test
    void 側が逆の内訳は_差し引いて比べる() {
        仕訳明細の集まり 明細 = 明細(内訳の行(1, 貸借区分.貸方, 500), 行(2, 貸借区分.借方, "11100", 500));

        assertThatCode(() -> ポリシー.確かめる(明細, List.of(残高("11410", 貸借区分.貸方, 500))))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> ポリシー.確かめる(明細, List.of(残高("11410", 貸借区分.借方, 500))))
                .hasMessageContaining("差額 1,000 円");
    }

    @Test
    void 取引先が必須の科目に残高がなければ_内訳があっても断る() {
        仕訳明細の集まり 明細 = 明細(内訳の行(1, 貸借区分.借方, 700), 行(2, 貸借区分.貸方, "31110", 700));

        assertThatThrownBy(() -> ポリシー.確かめる(明細, List.of())).hasMessageContaining("差額 700 円");
    }

    @Test
    void 内訳がなく残高だけがあれば_断る() {
        仕訳明細の集まり 明細 = 明細(行(1, 貸借区分.借方, "11100", 100), 行(2, 貸借区分.貸方, "31110", 100));
        List<科目の残高> 残高だけ = List.of(残高("11410", 貸借区分.借方, 1_000));

        assertThatThrownBy(() -> ポリシー.確かめる(明細, 残高だけ))
                .hasMessage("科目 11410（売掛金）の内訳の合計が、科目の残高と合いません（差額 1,000 円）。");
    }

    private static 勘定科目 科目(String コード, String 名称, 取引要素区分 区分) {
        return 勘定科目.新しく作る(new 勘定科目コード(コード), new 勘定科目名(名称),
                new 科目の分類(区分, Optional.empty()), new 表示順(Integer.parseInt(コード)));
    }

    private static 勘定科目 取引先が必須(勘定科目 元) {
        return new 勘定科目(元.コード(), 元.名称(), 元.分類(), 元.集計(), 元.表示順(), true, true);
    }

    private static 仕訳明細の集まり 明細(仕訳明細... 行の一覧) {
        return new 仕訳明細の集まり(List.of(行の一覧));
    }

    private static 仕訳明細 行(int 番号, 貸借区分 側, String コード, long 円) {
        return 行(番号, 側, コード, 円, 内訳.なし());
    }

    private static 仕訳明細 内訳の行(int 番号, 貸借区分 側, long 円) {
        return 行(番号, 側, "11410", 円, new 内訳(Optional.of(new 取引先コード("C-001")), Optional.empty()));
    }

    private static 仕訳明細 行(int 番号, 貸借区分 側, String コード, long 円, 内訳 内訳) {
        return 仕訳明細.片側(new 行番号(番号), new 仕訳貸借明細(
                側, new 勘定科目コード(コード), new 仕訳金額(金額.円(円)), new 税区分コード("99"), 内訳));
    }

    private static 科目の残高 残高(String コード, 貸借区分 側, long 円) {
        return new 科目の残高(new 勘定科目コード(コード), 側, 金額.円(円));
    }
}
