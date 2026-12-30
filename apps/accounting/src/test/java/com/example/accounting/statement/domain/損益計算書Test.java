package com.example.accounting.statement.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.ledger.domain.科目の増減;
import com.example.accounting.ledger.domain.科目の増減の一覧;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目の一覧;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.費用区分;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 損益計算書の組み立て（US-20）。 */
class 損益計算書Test {

    private static final 勘定科目の一覧 科目 = new 勘定科目の一覧(List.of(
            科目を作る("11410", "売掛金", 取引要素区分.資産),
            科目を作る("41110", "売上高", 取引要素区分.収益),
            科目を作る("51110", "売上原価", 取引要素区分.費用),
            科目を作る("61110", "給料手当", 取引要素区分.費用),
            科目を作る("71110", "受取利息", 取引要素区分.収益),
            科目を作る("81110", "支払利息", 取引要素区分.費用),
            科目を作る("91100", "固定資産売却益", 取引要素区分.収益),
            科目を作る("92100", "固定資産除却損", 取引要素区分.費用),
            科目を作る("93100", "法人税、住民税及び事業税", 取引要素区分.費用)));

    @Test
    void 段階ごとの利益を_科目の小計の間に示す() {
        var 表 = 損益計算書.作る(科目, new 科目の増減の一覧(List.of(
                増減("11410", 9_999, 0), 増減("41110", 0, 1_000), 増減("51110", 400, 0), 増減("61110", 300, 0),
                増減("71110", 0, 50), 増減("81110", 20, 0), 増減("91100", 0, 7), 増減("92100", 9, 0),
                増減("93100", 100, 0))));

        assertThat(表.行().stream().map(損益計算書Test::一行にする))
                .containsExactly(
                        "売上高=1000", " 売上高=1000", "売上原価=400", " 売上原価=400", "売上総利益=600",
                        "販売費及び一般管理費=300", " 給料手当=300", "営業利益=300",
                        "営業外収益=50", " 受取利息=50", "営業外費用=20", " 支払利息=20", "経常利益=330",
                        "特別利益=7", " 固定資産売却益=7", "特別損失=9", " 固定資産除却損=9", "税引前当期純利益=328",
                        "法人税等=100", " 法人税、住民税及び事業税=100", "当期純利益=228");
        assertThat(表.当期純利益()).isEqualTo(金額.円(228));
    }

    @Test
    void 費用が収益を超えれば_当期純利益は負になる() {
        var 表 = 損益計算書.作る(科目, new 科目の増減の一覧(List.of(増減("61110", 5, 0))));

        assertThat(表.当期純利益()).isEqualTo(金額.円(-5));
        assertThat(表.行()).filteredOn(財務諸表の行::科目の行).extracting(財務諸表の行::名称).containsExactly("給料手当");
    }

    private static String 一行にする(財務諸表の行 行) {
        return (行.科目の行() ? " " : "") + 行.名称() + "=" + 行.金額().値().toPlainString();
    }

    private static 科目の増減 増減(String コード, long 借方, long 貸方) {
        return new 科目の増減(new 勘定科目コード(コード), 金額.円(借方), 金額.円(貸方));
    }

    private static 勘定科目 科目を作る(String コード, String 名称, 取引要素区分 区分) {
        return 勘定科目.新しく作る(new 勘定科目コード(コード), new 勘定科目名(名称),
                new 科目の分類(区分, Optional.of(費用区分.固定費).filter(固定 -> 区分 == 取引要素区分.費用)),
                new 表示順(Integer.parseInt(コード)));
    }
}
