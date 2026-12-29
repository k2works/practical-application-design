package com.example.accounting.journal.application;

import static com.example.accounting.testsupport.仕訳の例.行;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.journal.domain.仕訳明細;
import com.example.accounting.journal.domain.仕訳明細の集まり;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定仕訳;
import com.example.accounting.journal.domain.訂正の日付;
import com.example.accounting.journal.domain.訂正理由;
import com.example.accounting.journal.domain.訂正要求ID;
import com.example.accounting.ledger.application.総勘定元帳の照会;
import com.example.accounting.ledger.application.試算表の照会;
import com.example.accounting.ledger.domain.元帳の条件;
import com.example.accounting.ledger.domain.照会する期間;
import com.example.accounting.ledger.domain.総勘定元帳;
import com.example.accounting.master.application.勘定科目の登録;
import com.example.accounting.master.domain.勘定科目;
import com.example.accounting.master.domain.勘定科目名;
import com.example.accounting.master.domain.取引要素区分;
import com.example.accounting.master.domain.科目の分類;
import com.example.accounting.master.domain.表示順;
import com.example.accounting.master.domain.貸借区分;
import com.example.accounting.journal.domain.内訳;
import com.example.accounting.shared.勘定科目コード;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.業務ルール違反;
import com.example.accounting.testsupport.監査の読み取り;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 期首残高の登録と帳簿への反映が、H2 と PostgreSQL で同じに動く（US-06）。 */
interface 期首残高の登録の契約 {

    操作者 経理 = new 操作者("keiri");

    期首残高の登録 登録();

    仕訳の訂正 訂正();

    試算表の照会 試算表();

    総勘定元帳の照会 元帳();

    勘定科目の登録 科目の登録();

    JdbcTemplate jdbcTemplate();

    @BeforeEach
    default void 資本金を足す() {
        if (jdbcTemplate().queryForList("SELECT 1 FROM \"勘定科目マスタ\" WHERE \"勘定科目コード\" = '31110'").isEmpty()) {
            科目の登録().登録する(勘定科目.新しく作る(new 勘定科目コード("31110"), new 勘定科目名("資本金"),
                    new 科目の分類(取引要素区分.純資産, Optional.empty()), new 表示順(31110)), 経理);
        }
    }

    @Test
    default void 登録すると_期首残高の仕訳が確定し_月初残高に入る() {
        確定仕訳 仕訳 = 登録().登録する(新しい要求(), 資本金の元入れ(1_000), 経理);

        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', "仕訳番号", "起票日", "仕訳区分", "仕訳状態", "決算仕訳フラグ")
                FROM "仕訳" WHERE "ID" = ?""", String.class, 仕訳.番号().値()))
                .isEqualTo("J-2027-000001/2027-04-01/期首残高/確定/0");
        assertThat(残高の行()).containsExactly("1/11410/1000/0/0", "1/31110/1000/0/0");
        assertThat(監査の読み取り.すべて(jdbcTemplate())).contains("keiri/確定/成功/仕訳/J-2027-000001");
    }

    @Test
    default void 試算表と元帳の開始残高に出て_元帳の行には出ない() {
        登録().登録する(新しい要求(), 資本金の元入れ(1_000), 経理);

        for (String 月 : List.of("2027-04-01/2027-04-30", "2027-06-01/2027-06-30")) {
            照会する期間 期間 = 期間(月);
            assertThat(試算表().照会する(期間).試算表().行())
                    .extracting(行 -> 行.コード().値() + "/" + 行.開始残高().値().toPlainString()
                            + "/" + 行.期間中().借方().値().toPlainString())
                    .containsExactly("11410/1000/0", "31110/1000/0");
            総勘定元帳 帳 = 元帳().照会する(期間, new 元帳の条件(new 勘定科目コード("31110"), 内訳.なし()));
            assertThat(帳.開始残高().値()).isEqualByComparingTo("1000");
            assertThat(帳.行().値()).isEmpty();
        }
    }

    @Test
    default void 貸借が一致しなければ_何も残さず理由を示す() {
        仕訳明細の集まり 不一致 = 明細(行(1, 貸借区分.借方, "11410", 1_000, "99"), 行(2, 貸借区分.貸方, "31110", 900, "99"));
        期首残高の登録 窓口 = 登録();
        保存要求ID 要求 = 新しい要求();

        assertThatThrownBy(() -> 窓口.登録する(要求, 不一致, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("貸借が一致していません");

        assertThat(仕訳の件数()).isZero();
        assertThat(残高の行()).isEmpty();
    }

    @Test
    default void 収益と費用の科目には入力できない() {
        仕訳明細の集まり 収益 = 明細(行(1, 貸借区分.借方, "11410", 1_000, "99"), 行(2, 貸借区分.貸方, "41110", 1_000, "99"));
        期首残高の登録 窓口 = 登録();
        保存要求ID 要求 = 新しい要求();

        assertThatThrownBy(() -> 窓口.登録する(要求, 収益, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("貸借対照表の科目ではない");

        assertThat(仕訳の件数()).isZero();
    }

    @Test
    default void 登録は1回だけで_同じ要求の再送には同じ結果を返す() {
        期首残高の登録 窓口 = 登録();
        保存要求ID 要求 = 新しい要求();
        保存要求ID ほかの要求 = 新しい要求();
        仕訳明細の集まり 内容 = 資本金の元入れ(1_000);
        仕訳明細の集まり ほかの内容 = 資本金の元入れ(2_000);
        確定仕訳 最初 = 窓口.登録する(要求, 内容, 経理);

        assertThat(窓口.登録する(要求, 内容, 経理).通し番号()).isEqualTo(最初.通し番号());
        assertThatThrownBy(() -> 窓口.登録する(要求, ほかの内容, 経理)).isInstanceOf(業務ルール違反.class);
        assertThatThrownBy(() -> 窓口.登録する(ほかの要求, ほかの内容, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("期首残高は登録済みです");
        assertThat(仕訳の件数()).isOne();
    }

    @Test
    default void 同時に登録しても_1件だけ() throws InterruptedException {
        try (ExecutorService 実行 = Executors.newFixedThreadPool(4)) {
            List<Callable<確定仕訳>> 要求 = Stream.generate(() -> (Callable<確定仕訳>) () ->
                    登録().登録する(新しい要求(), 資本金の元入れ(1_000), 経理)).limit(4).toList();
            assertThat(実行.invokeAll(要求)).filteredOn(一つ -> 一つ.state() == Future.State.SUCCESS).hasSize(1);
        }

        assertThat(仕訳の件数()).isOne();
    }

    @Test
    default void 期首残高の仕訳は_訂正できない() {
        確定仕訳 仕訳 = 登録().登録する(新しい要求(), 資本金の元入れ(1_000), 経理);
        仕訳の訂正 訂正器 = 訂正();
        訂正の指示 指示 = new 訂正の指示(仕訳.番号(), new 訂正の日付(LocalDate.parse("2027-04-01")),
                new 訂正理由("金額の誤り"), new 訂正要求ID(UUID.randomUUID().toString()), Optional.empty());

        assertThatThrownBy(() -> 訂正器.訂正する(指示, 経理))
                .isInstanceOf(業務ルール違反.class).hasMessageContaining("期首残高の仕訳は訂正できません");
    }

    default 保存要求ID 新しい要求() {
        return new 保存要求ID(UUID.randomUUID().toString());
    }

    default 仕訳明細の集まり 資本金の元入れ(long 円) {
        return 明細(行(1, 貸借区分.借方, "11410", 円, "99"), 行(2, 貸借区分.貸方, "31110", 円, "99"));
    }

    default 仕訳明細の集まり 明細(仕訳明細 一, 仕訳明細 二) {
        return new 仕訳明細の集まり(List.of(一, 二));
    }

    default 照会する期間 期間(String 範囲) {
        String[] 日 = 範囲.split("/");
        return 照会する期間.選ぶ(試算表().選べる期間(), LocalDate.parse(日[0]), LocalDate.parse(日[1]));
    }

    /** 月度、科目、月初残高、借方、貸方。 */
    default List<String> 残高の行() {
        return jdbcTemplate().queryForList("""
                SELECT CONCAT_WS('/', "月度", "勘定科目コード", "月初残高", "借方金額", "貸方金額")
                FROM "月次勘定科目残高" ORDER BY "月度", "勘定科目コード\"""", String.class);
    }

    default int 仕訳の件数() {
        return jdbcTemplate().queryForList("SELECT \"ID\" FROM \"仕訳\"", Integer.class).size();
    }
}
