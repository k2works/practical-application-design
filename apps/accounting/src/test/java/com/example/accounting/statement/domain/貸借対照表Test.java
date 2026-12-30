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
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 貸借対照表の組み立て（US-19）。 */
class 貸借対照表Test {

    private static final 勘定科目の一覧 科目 = new 勘定科目の一覧(List.of(
            科目を作る("11100", "現金", 取引要素区分.資産),
            科目を作る("11410", "売掛金", 取引要素区分.資産),
            科目を作る("12100", "建物", 取引要素区分.資産),
            科目を作る("21510", "仮受消費税", 取引要素区分.負債),
            科目を作る("31110", "資本金", 取引要素区分.純資産),
            科目を作る("41110", "売上高", 取引要素区分.収益),
            科目を作る("61110", "給料手当", 取引要素区分.費用)));

    private final 貸借対照表 表 = 貸借対照表.作る(科目, new 科目の増減の一覧(List.of(
            増減("11410", 1_100, 300), 増減("12100", 500, 0), 増減("21510", 0, 100),
            増減("31110", 0, 500), 増減("41110", 0, 1_000), 増減("61110", 300, 0))));

    @Test
    void 流動と固定に分けて_残高のある科目を小計の下に並べる() {
        assertThat(行(表.資産の部())).containsExactly("流動資産=800", " 売掛金=800", "固定資産=500", " 建物=500");
        assertThat(行(表.負債の部())).containsExactly("流動負債=100", " 仮受消費税=100", "固定負債=0");
    }

    @Test
    void 当期の利益を純資産に示し_貸借が一致する() {
        assertThat(行(表.純資産の部())).containsExactly(" 資本金=500", " 当期の利益=700");
        assertThat(表.当期の利益()).isEqualTo(金額.円(700));
        assertThat(表.資産の合計()).isEqualTo(金額.円(1_300));
        assertThat(表.負債と純資産の合計()).isEqualTo(金額.円(1_300));
        assertThat(表.貸借が一致する()).isTrue();
    }

    @Test
    void 残高の記録が片側だけなら_一致しない() {
        var 壊れた表 = 貸借対照表.作る(科目, new 科目の増減の一覧(List.of(増減("11410", 1, 0))));

        assertThat(壊れた表.貸借が一致する()).isFalse();
    }

    private static List<String> 行(貸借対照表の部 部) {
        return 部.行().stream()
                .map(一行 -> (一行.科目の行() ? " " : "") + 一行.名称() + "=" + 一行.金額().値().toPlainString())
                .toList();
    }

    private static 科目の増減 増減(String コード, long 借方, long 貸方) {
        return new 科目の増減(new 勘定科目コード(コード), 金額.円(借方), 金額.円(貸方));
    }

    private static 勘定科目 科目を作る(String コード, String 名称, 取引要素区分 区分) {
        return 勘定科目.新しく作る(new 勘定科目コード(コード), new 勘定科目名(名称),
                new 科目の分類(区分,
                Optional.of(費用区分.固定費).filter(固定 -> 区分 == 取引要素区分.費用)), new 表示順(Integer.parseInt(コード)));
    }
}
