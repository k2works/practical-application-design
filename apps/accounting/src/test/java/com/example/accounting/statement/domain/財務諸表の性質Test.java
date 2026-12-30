package com.example.accounting.statement.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.ledger.domain.科目の増減;
import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import com.example.accounting.testsupport.性質;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** IT5 の完了条件の性質（US-19、US-20）。 */
class 財務諸表の性質Test {

    private static final 勘定科目の一覧 科目 = new 勘定科目の一覧(List.of(
            科目を作る("11410", "売掛金", 取引要素区分.資産),
            科目を作る("21510", "仮受消費税", 取引要素区分.負債),
            科目を作る("41110", "売上高", 取引要素区分.収益),
            科目を作る("61110", "給料手当", 取引要素区分.費用)));

    @Test
    void 貸借の一致した取引からなる貸借対照表は_いつも一致する() {
        性質.いつも成り立つ(乱数 -> {
            貸借対照表 表 = 貸借対照表.作る(科目, 乱数の取引(乱数));

            assertThat(表.資産の合計()).isEqualTo(表.負債と純資産の合計());
        });
    }

    /** 損益計算書を作る Bolt 31-3 で wip を外す。 */
    @Tag("wip")
    @Test
    void 貸借対照表の当期の利益は_損益計算書の当期純利益と一致する() {
        性質.いつも成り立つ(乱数 -> {
            科目の増減の一覧 取引 = 乱数の取引(乱数);

            assertThat(貸借対照表.作る(科目, 取引).当期の利益()).isEqualTo(損益計算書.作る(科目, 取引).当期純利益());
        });
    }

    private static 科目の増減の一覧 乱数の取引(RandomGenerator 乱数) {
        long 一つ目 = 乱数.nextLong(1_000_000_000L);
        long 二つ目 = 乱数.nextLong(1_000_000_000L);
        long 三つ目 = 乱数.nextLong(1_000_000_000L);
        long 四つ目 = 乱数.nextLong(1_000_000_000L);
        return new 科目の増減の一覧(List.of(
                一つ("11410", 一つ目, 四つ目), 一つ("21510", 二つ目, 一つ目),
                一つ("41110", 三つ目, 二つ目), 一つ("61110", 四つ目, 三つ目)));
    }

    private static 科目の増減 一つ(String コード, long 借方, long 貸方) {
        return new 科目の増減(new 勘定科目コード(コード), 金額.円(借方), 金額.円(貸方));
    }

    private static 勘定科目 科目を作る(String コード, String 名称, 取引要素区分 区分) {
        return 勘定科目.新しく作る(new 勘定科目コード(コード), new 勘定科目名(名称),
                new 科目の分類(区分,
                Optional.of(費用区分.固定費).filter(固定 -> 区分 == 取引要素区分.費用)), new 表示順(Integer.parseInt(コード)));
    }
}
