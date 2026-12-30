package com.example.accounting.ledger.domain;

import static com.example.accounting.testsupport.仕訳の例.内訳;
import static com.example.accounting.testsupport.仕訳の例.内訳付き;
import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.journal.domain.仕訳の分類;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳番号;
import com.example.accounting.journal.domain.確定の記録;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import com.example.accounting.shared.金額;
import com.example.accounting.testsupport.仕訳の例;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** 確定した仕訳から、月次の残高に足す額を科目ごとに求める。 */
class 残高の増減Test {

    private static final 会計期間ID 四月 = new 会計期間ID(new 決算期(2027), new 月度(1));

    @Test
    void 同じ科目の明細は_借方と貸方を分けて合計する() {
        残高の増減 増減 = 残高の増減.仕訳から求める(確定した(仕訳の例.仕訳("2027-04-10",
                行(1, 貸借区分.貸方, "41110", 300, "10"), 行(2, 貸借区分.借方, "11410", 500, "99"),
                行(3, 貸借区分.貸方, "41110", 400, "10"), 行(4, 貸借区分.借方, "41110", 200, "10"))));

        assertThat(増減.期間()).isEqualTo(四月);
        assertThat(増減.内訳ごと().値()).containsExactly(増減("11410", 500, 0), 増減("41110", 200, 700));
    }

    @Test
    void 同じ科目でも_取引先か製品が違えば分けて合計し_指定なしを先に並べる() {
        残高の増減 増減 = 残高の増減.仕訳から求める(確定した(仕訳の例.仕訳("2027-04-10",
                内訳付き(行(1, 貸借区分.貸方, "41110", 300, "10"), 内訳("C-001", "P-002")),
                内訳付き(行(2, 貸借区分.貸方, "41110", 400, "10"), 内訳("C-001", "P-001")),
                行(3, 貸借区分.貸方, "41110", 100, "10"),
                内訳付き(行(4, 貸借区分.貸方, "41110", 200, "10"), 内訳("C-001", "P-001")))));

        assertThat(増減.内訳ごと().値()).containsExactly(
                増減("41110", 0, 100), 増減("41110", "C-001", "P-001", 0, 600), 増減("41110", "C-001", "P-002", 0, 300));
    }

    private static 内訳の増減 増減(String 科目, long 借方, long 貸方) {
        return 増減(科目, "", "", 借方, 貸方);
    }

    private static 内訳の増減 増減(String 科目, String 取引先, String 製品, long 借方, long 貸方) {
        return new 内訳の増減(new 勘定科目コード(科目), 内訳(取引先, 製品), 金額.円(借方), 金額.円(貸方));
    }

    private static 確定仕訳 確定した(仕訳の内容 内容) {
        return new 確定仕訳(new 仕訳ID(1), new 仕訳番号("J-2027-000001"), 四月, 内容, new 確定の記録(
                new 確定要求ID("request-1"), new 操作者("keiri"), LocalDateTime.of(2027, 4, 10, 9, 0)), 仕訳の分類.通常の仕訳());
    }
}
