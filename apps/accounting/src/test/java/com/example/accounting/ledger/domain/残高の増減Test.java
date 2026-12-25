package com.example.accounting.ledger.domain;

import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;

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
        assertThat(増減.科目ごと().値()).containsExactly(増減("11410", 500, 0), 増減("41110", 200, 700));
    }

    private static 科目の増減 増減(String 科目, long 借方, long 貸方) {
        return new 科目の増減(new 勘定科目コード(科目), 金額.円(借方), 金額.円(貸方));
    }

    private static 確定仕訳 確定した(仕訳の内容 内容) {
        return new 確定仕訳(new 仕訳ID(1), new 仕訳番号("J-2027-000001"), 四月, 内容, new 確定の記録(
                new 確定要求ID("request-1"), new 操作者("keiri"), LocalDateTime.of(2027, 4, 10, 9, 0)));
    }
}
