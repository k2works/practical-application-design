package com.example.accounting.ledger.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳番号;
import com.example.accounting.journal.domain.訂正の印;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 元帳の残高の推移と合計（US-14）。 */
class 総勘定元帳Test {

    @Test
    void 資産の科目は_借方で増え_貸方で減る() {
        総勘定元帳 元帳 = 総勘定元帳.作る(科目("11410", 取引要素区分.資産), 増減("11410", 500, 100),
                new 元帳の動きの一覧(List.of(動き(1, 300, 0), 動き(2, 0, 200))));

        assertThat(元帳.開始残高()).isEqualTo(金額.円(400));
        assertThat(元帳.行().値()).extracting(元帳の行::残高).containsExactly(金額.円(700), 金額.円(500));
        assertThat(元帳.終了残高()).isEqualTo(金額.円(500));
        assertThat(元帳.行().借方の合計()).isEqualTo(金額.円(300));
        assertThat(元帳.行().貸方の合計()).isEqualTo(金額.円(200));
    }

    @Test
    void 負債の科目は_貸方で増える() {
        総勘定元帳 元帳 = 総勘定元帳.作る(科目("21110", 取引要素区分.負債), 増減("21110", 0, 1_000),
                new 元帳の動きの一覧(List.of(動き(1, 0, 300), 動き(2, 100, 0))));

        assertThat(元帳.開始残高()).isEqualTo(金額.円(1_000));
        assertThat(元帳.行().値()).extracting(元帳の行::残高).containsExactly(金額.円(1_300), 金額.円(1_200));
    }

    @Test
    void 動きがなければ_終了残高は開始残高() {
        総勘定元帳 元帳 = 総勘定元帳.作る(
                科目("11410", 取引要素区分.資産), 増減("11410", 500, 0), new 元帳の動きの一覧(List.of()));

        assertThat(元帳.終了残高()).isEqualTo(金額.円(500));
        assertThat(元帳.行().借方の合計()).isEqualTo(金額.円(0));
    }

    private static 勘定科目 科目(String コード, 取引要素区分 区分) {
        return 勘定科目.新しく作る(new 勘定科目コード(コード), new 勘定科目名("見本の科目"),
                new 科目の分類(区分, Optional.empty()), new 表示順(1));
    }

    private static 科目の増減 増減(String コード, long 借方, long 貸方) {
        return new 科目の増減(new 勘定科目コード(コード), 金額.円(借方), 金額.円(貸方));
    }

    private static 元帳の動き 動き(int 番号, long 借方, long 貸方) {
        return new 元帳の動き(new 仕訳ID(番号), LocalDate.of(2027, 4, 番号), new 仕訳番号("J-2027-00000" + 番号),
                "見本", new 訂正の印(false, false, false), Optional.empty(), 金額.円(借方), 金額.円(貸方));
    }
}
