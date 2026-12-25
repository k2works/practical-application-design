package com.example.accounting.testsupport;

import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.仕訳貸借明細;
import com.example.accounting.journal.domain.摘要;
import com.example.accounting.journal.domain.行番号;
import com.example.accounting.journal.domain.起票日;
import com.example.accounting.master.domain.税区分コード;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.仕訳金額;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.金額;
import java.time.LocalDate;
import java.util.List;

/** 仕訳の準備で作る科目を使った、仕訳の内容の例。 */
public final class 仕訳の例 {

    private 仕訳の例() {
    }

    /** 借方 売掛金、貸方 売上高・仮受消費税の、貸借が一致した仕訳。税抜の額は 10 円単位で渡す。 */
    public static 仕訳の内容 税込の売上(String 日付, long 税抜) {
        long 消費税 = 税抜 / 10;
        return 仕訳(日付, 行(1, 貸借区分.借方, "11410", 税抜 + 消費税, "99"),
                行(2, 貸借区分.貸方, "41110", 税抜, "10"), 行(3, 貸借区分.貸方, "21510", 消費税, "99"));
    }

    public static 仕訳の内容 仕訳(String 日付, 仕訳明細... 行) {
        return new 仕訳の内容(new 起票日(LocalDate.parse(日付)), new 摘要("見本の売上"), new 仕訳明細の集まり(List.of(行)));
    }

    public static 仕訳明細 行(int 番号, 貸借区分 側, String 科目, long 円, String 税区分) {
        return 仕訳明細.片側(new 行番号(番号), new 仕訳貸借明細(
                側, new 勘定科目コード(科目), new 仕訳金額(金額.円(円)), new 税区分コード(税区分)));
    }
}
