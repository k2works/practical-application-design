package com.example.accounting.closing.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.journal.application.下書きの保存;
import com.example.accounting.journal.application.仕訳の確定;
import com.example.accounting.journal.application.仕訳の訂正;
import com.example.accounting.journal.application.期首残高の指示;
import com.example.accounting.journal.application.期首残高の登録;
import com.example.accounting.journal.application.訂正の指示;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.shared.会計期間ID;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.月度;
import com.example.accounting.shared.決算期;
import com.example.accounting.testsupport.仕訳の例;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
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

    仕訳の訂正 訂正();

    期首残高の登録 期首残高();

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

    @Test
    default void 締めた月には_下書きも訂正も期首残高の登録し直しもできず_残高は変わらない() {
        var 期首 = 期首残高().登録する(期首残高の指示を作る(1_000, Optional.empty()), 経理);
        var 売上 = 記帳する(仕訳の例.税込の売上("2027-04-10", 1_000));
        締める(1);
        List<String> 承認の時 = 残高(1);

        下書きの保存 保存器 = 保存();
        保存要求ID 保存の要求 = new 保存要求ID(UUID.randomUUID().toString());
        仕訳の内容 四月の仕訳 = 仕訳の例.税込の売上("2027-04-20", 100);
        assertThatThrownBy(() -> 保存器.保存する(保存の要求, 四月の仕訳, 経理))
                .isInstanceOf(起票日の誤り.class);

        仕訳の訂正 訂正器 = 訂正();
        訂正の指示 四月の訂正 = 訂正の指示を作る(売上.番号(), "2027-04-30");
        assertThatThrownBy(() -> 訂正器.訂正する(四月の訂正, 経理)).isInstanceOf(業務ルール違反.class);

        期首残高の登録 期首の窓口 = 期首残高();
        期首残高の指示 登録し直し = 期首残高の指示を作る(2_000, Optional.of(期首.番号()));
        assertThatThrownBy(() -> 期首の窓口.登録する(登録し直し, 経理)).isInstanceOf(業務ルール違反.class);

        assertThat(残高(1)).isEqualTo(承認の時);

        // 締めた月の仕訳は、次の月の日付で訂正する。締めた月の残高は動かない。
        訂正器.訂正する(訂正の指示を作る(売上.番号(), "2027-05-10"), 経理);

        assertThat(残高(1)).isEqualTo(承認の時);
    }

    private static 訂正の指示 訂正の指示を作る(仕訳ID 元, String 日付) {
        return new 訂正の指示(元, new 訂正の日付(LocalDate.parse(日付)), new 訂正理由("金額の誤り"),
                new 訂正要求ID(UUID.randomUUID().toString()), Optional.empty());
    }

    private static 期首残高の指示 期首残高の指示を作る(long 額, Optional<仕訳ID> 打ち消す仕訳) {
        var 明細 = new 仕訳明細の集まり(List.of(
                仕訳の例.行(1, 貸借区分.借方, "11410", 額, "99"), 仕訳の例.行(2, 貸借区分.貸方, "21510", 額, "99")));
        return new 期首残高の指示(new 保存要求ID(UUID.randomUUID().toString()), 明細, List.of(), 打ち消す仕訳);
    }

    private 確定仕訳 記帳する(仕訳の内容 内容) {
        var 下書き = 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き();
        return 確定().確定する(下書き.番号(), 1, new 確定要求ID(UUID.randomUUID().toString()), 経理);
    }

    private void 締める(int 月度) {
        var 対象 = new 会計期間ID(new 決算期(2027), new 月度(月度));
        申請().申請する(対象, 経理);
        int 申請の番号 = Objects.requireNonNull(jdbcTemplate().queryForObject(
                "SELECT MAX(\"ID\") FROM \"会計期間履歴データ\"", Integer.class));
        承認().承認する(対象, 申請の番号, new 操作者("keiri"));
    }

    /** 科目/決算仕訳フラグ/月初残高/月末残高。 */
    private List<String> 残高(int 月度) {
        return jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "勘定科目コード", "決算仕訳フラグ", "月初残高", "月末残高")
                FROM "月次勘定科目残高" WHERE "決算期" = 2027 AND "月度" = ?
                ORDER BY "勘定科目コード", "決算仕訳フラグ\"""", String.class, 月度);
    }
}
