package com.example.accounting.ledger.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import com.example.accounting.testsupport.性質;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Test;

/** 試算表の残高の向きと、合計の一致（US-15）。 */
class 合計残高試算表Test {

    private static final 勘定科目の一覧 科目 = new 勘定科目の一覧(List.of(
            科目を作る("11410", "売掛金", 取引要素区分.資産),
            科目を作る("21510", "仮受消費税", 取引要素区分.負債),
            科目を作る("41110", "売上高", 取引要素区分.収益)));

    @Test
    void 残高は_科目の通常の側を正にして_期間の増減を足す() {
        合計残高試算表 試算表 = 合計残高試算表.作る(科目,
                増減(一つ("11410", 300, 0), 一つ("41110", 0, 300)),
                増減(一つ("11410", 110, 400), 一つ("41110", 90, 0), 一つ("21510", 200, 0)));

        assertThat(試算表.行().stream().map(合計残高試算表Test::残高の並び)).containsExactly(
                "11410/300/110/400/10", "21510/0/200/0/-200", "41110/300/90/0/210");
        assertThat(試算表.借方の合計()).isEqualTo(金額.円(400));
        assertThat(試算表.貸方の合計()).isEqualTo(金額.円(400));
        assertThat(試算表.貸借が一致する()).isTrue();
    }

    @Test
    void 動きも残高もない科目は出さず_残高だけがある科目は出す() {
        合計残高試算表 試算表 = 合計残高試算表.作る(科目,
                増減(一つ("11410", 100, 0), 一つ("41110", 0, 100)), 増減());

        assertThat(試算表.行().stream().map(合計残高試算表Test::残高の並び)).containsExactly(
                "11410/100/0/0/100", "41110/100/0/0/100");
        assertThat(試算表.貸借が一致する()).isTrue();
    }

    @Test
    void 期間の増減か_期間より前の残高が食い違えば_一致しない() {
        科目の増減の一覧 食い違い = 増減(一つ("11410", 100, 0), 一つ("41110", 0, 99));

        assertThat(合計残高試算表.作る(科目, 増減(), 食い違い).貸借が一致する()).isFalse();
        assertThat(合計残高試算表.作る(科目, 食い違い, 増減()).貸借が一致する()).isFalse();
    }

    /** 性質 P-4。貸借の一致した取引だけからなる記録は、期間をどこで区切っても一致する。 */
    @Test
    void 貸借の一致した取引を集めた試算表は_いつも一致する() {
        性質.いつも成り立つ(乱数 -> assertThat(
                合計残高試算表.作る(科目, 乱数の取引(乱数), 乱数の取引(乱数)).貸借が一致する()).isTrue());
    }

    private static 科目の増減の一覧 乱数の取引(RandomGenerator 乱数) {
        long 一つ目 = 乱数.nextLong(1_000_000_000L);
        long 二つ目 = 乱数.nextLong(1_000_000_000L);
        long 三つ目 = 乱数.nextLong(1_000_000_000L);
        return 増減(一つ("11410", 一つ目, 三つ目), 一つ("21510", 二つ目, 一つ目), 一つ("41110", 三つ目, 二つ目));
    }

    private static String 残高の並び(試算表の行 行) {
        return String.join("/", 行.コード().値(), 行.開始残高().値().toString(),
                行.期間中().借方().値().toString(), 行.期間中().貸方().値().toString(), 行.終了残高().値().toString());
    }

    private static 科目の増減の一覧 増減(科目の増減... 増減) {
        return new 科目の増減の一覧(List.of(増減));
    }

    private static 科目の増減 一つ(String コード, long 借方, long 貸方) {
        return new 科目の増減(new 勘定科目コード(コード), 金額.円(借方), 金額.円(貸方));
    }

    private static 勘定科目 科目を作る(String コード, String 名称, 取引要素区分 区分) {
        return 勘定科目.新しく作る(new 勘定科目コード(コード), new 勘定科目名(名称),
                new 科目の分類(区分, Optional.empty()), new 表示順(Integer.parseInt(コード)));
    }
}
