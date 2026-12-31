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
import com.example.accounting.period.domain.差し戻しの理由;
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
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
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
        // 照会は借方・貸方の累計から残高を導く。締めで確定した月末残高が、それと一致することを確かめる。
        assertThat(jdbcTemplate().queryForObject("""
                SELECT COUNT(*) FROM (SELECT "勘定科目コード" AS c, SUM("月末残高") AS v FROM "月次勘定科目残高"
                    WHERE "決算期" = 2027 AND "月度" = 2 GROUP BY "勘定科目コード") s
                JOIN (SELECT "勘定科目コード" AS c, SUM("借方金額" - "貸方金額") AS v FROM "月次勘定科目残高"
                    WHERE "決算期" = 2027 AND "月度" <= 2 GROUP BY "勘定科目コード") m ON m.c = s.c
                WHERE s.v = CASE WHEN s.c = '11410' THEN m.v ELSE -m.v END""", Integer.class)).isEqualTo(3);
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

    @Test
    default void 締めた後の期首残高の訂正は_締めた月を変えず_次の月の残高に反映する() {
        var 期首 = 期首残高().登録する(期首残高の指示を作る(1_000, Optional.empty()), 経理);
        締める(1);
        仕訳の内容 正しい期首 = 仕訳の例.仕訳("2027-05-01",
                仕訳の例.行(1, 貸借区分.借方, "11410", 2_000, "99"), 仕訳の例.行(2, 貸借区分.貸方, "21510", 2_000, "99"));

        訂正().訂正する(new 訂正の指示(期首.番号(), new 訂正の日付(LocalDate.parse("2027-05-01")), new 訂正理由("金額の誤り"),
                new 訂正要求ID(UUID.randomUUID().toString()), Optional.of(正しい期首)), 経理);

        assertThat(残高(1)).containsExactly("11410/0/1000/1000", "21510/0/1000/1000");
        締める(2);
        assertThat(残高(2)).containsExactly("11410/0/1000/2000", "21510/0/1000/2000");
    }

    @Test
    default void 差し戻しと取り下げは_記帳可に戻し_履歴に残す() {
        var 四月 = 期間(1);
        申請().申請する(四月, true, 経理);
        承認().差し戻す(四月, 申請の番号(), new 差し戻しの理由("残高の確認"), 経理);
        申請().申請する(四月, true, 経理);
        申請().取り下げる(四月, 経理);

        assertThat(jdbcTemplate().queryForList(
                "SELECT CAST(\"締め操作\" AS VARCHAR) FROM \"会計期間履歴データ\" ORDER BY \"ID\"", String.class))
                .containsExactly("申請", "差し戻し", "申請", "取り下げ");
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CAST("会計期間状態" AS VARCHAR) FROM "会計期間マスタ" WHERE "決算期" = 2027 AND "月度" = 1""",
                String.class)).isEqualTo("記帳可");
    }

    @Test
    default void 同時に承認しても_1件だけ() throws InterruptedException {
        記帳する(仕訳の例.税込の売上("2027-04-10", 1_000));
        申請().申請する(期間(1), true, 経理);
        int 番号 = 申請の番号();
        締めの承認 承認器 = 承認();

        try (ExecutorService 実行 = Executors.newFixedThreadPool(4)) {
            List<Callable<Boolean>> 要求 = Stream.generate(() -> (Callable<Boolean>) () -> {
                承認器.承認する(期間(1), 番号, 経理);
                return true;
            }).limit(4).toList();
            assertThat(実行.invokeAll(要求)).filteredOn(一つ -> 一つ.state() == Future.State.SUCCESS).hasSize(1);
        }

        assertThat(残高(1)).containsExactly("11410/0/0/1100", "21510/0/0/100", "41110/0/0/1000");
    }

    private static 会計期間ID 期間(int 月度) {
        return new 会計期間ID(new 決算期(2027), new 月度(月度));
    }

    private int 申請の番号() {
        return Objects.requireNonNull(jdbcTemplate().queryForObject(
                "SELECT MAX(\"ID\") FROM \"会計期間履歴データ\"", Integer.class));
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
        申請().申請する(期間(月度), true, 経理);
        承認().承認する(期間(月度), 申請の番号(), 経理);
    }

    /** 科目/決算仕訳フラグ/月初残高/月末残高。 */
    private List<String> 残高(int 月度) {
        return jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "勘定科目コード", "決算仕訳フラグ", "月初残高", "月末残高")
                FROM "月次勘定科目残高" WHERE "決算期" = 2027 AND "月度" = ?
                ORDER BY "勘定科目コード", "決算仕訳フラグ\"""", String.class, 月度);
    }
}
