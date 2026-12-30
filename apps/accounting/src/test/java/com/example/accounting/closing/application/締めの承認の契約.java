package com.example.accounting.closing.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import com.example.accounting.testsupport.仕訳の例;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 締めの承認で、月次残高の月初と月末を確定する（データモデル 5.5.2）。データベースごとに確かめる。 */
interface 締めの承認の契約 {

    操作者 経理 = new 操作者("keiri");

    下書きの保存 保存();

    仕訳の確定 確定();

    締めの申請 申請();

    締めの承認 承認();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 承認した月の残高を確定し_動きのない科目も次の月へ繰り越す() {
        記帳する(仕訳の例.税込の売上("2027-04-10", 1_000));
        記帳する(仕訳の例.税込の売上("2027-04-30", 500).決算整理にする());
        締める(1);

        assertThat(残高(1)).containsExactly(
                "11410/0/0/1100", "11410/1/0/550", "21510/0/0/100", "21510/1/0/50", "41110/0/0/1000",
                "41110/1/0/500");

        締める(2);

        assertThat(残高(2)).containsExactly("11410/0/1650/1650", "21510/0/150/150", "41110/0/1500/1500");
    }

    private void 記帳する(仕訳の内容 内容) {
        var 下書き = 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き();
        確定().確定する(下書き.番号(), 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
    }

    private void 締める(int 月度) {
        var 対象 = new 会計期間ID(new 決算期(2027), new 月度(月度));
        申請().申請する(対象, 経理);
        承認().承認する(対象, new 操作者("keiri"));
    }

    /** 科目/決算仕訳フラグ/月初残高/月末残高。 */
    private List<String> 残高(int 月度) {
        return jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "勘定科目コード", "決算仕訳フラグ", "月初残高", "月末残高")
                FROM "月次勘定科目残高" WHERE "決算期" = 2027 AND "月度" = ?
                ORDER BY "勘定科目コード", "決算仕訳フラグ\"""", String.class, 月度);
    }
}
