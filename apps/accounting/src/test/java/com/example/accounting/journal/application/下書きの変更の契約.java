package com.example.accounting.journal.application;

import static com.example.accounting.testsupport.仕訳の例.税込の売上;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.accounting.journal.domain.下書き仕訳;
import com.example.accounting.journal.domain.仕訳ID;
import com.example.accounting.journal.domain.仕訳の不在;
import com.example.accounting.journal.domain.仕訳の内容;
import com.example.accounting.journal.domain.仕訳の確定済み;
import com.example.accounting.journal.domain.保存要求ID;
import com.example.accounting.journal.domain.確定要求ID;
import com.example.accounting.journal.domain.起票日の誤り;
import com.example.accounting.shared.操作者;
import com.example.accounting.shared.更新の競合;
import com.example.accounting.testsupport.監査の読み取り;
import com.example.accounting.testsupport.締めの割り込み;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** 下書きの修正と削除が、H2 と PostgreSQL で同じに動く（US-08）。 */
interface 下書きの変更の契約 {

    操作者 経理 = new 操作者("keiri");
    操作者 責任者 = new 操作者("sekinin");

    下書きの保存 保存();

    下書きの変更 変更();

    仕訳の確定 確定();

    JdbcTemplate jdbcTemplate();

    @Test
    default void 直すと内容が入れ替わり_版が進み_入力者は変わらない() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        仕訳の内容 直した内容 = 税込の売上("2027-05-20", 2_000);

        下書き仕訳 結果 = 変更().直す(番号, 1, 直した内容, 責任者).下書き();

        assertThat(結果.内容()).isEqualTo(直した内容);
        assertThat(結果.入力者()).isEqualTo(経理);
        assertThat(変更().読む(番号).版()).isEqualTo(2);
        assertThat(変更().読む(番号).下書き().内容()).isEqualTo(直した内容);
        assertThat(変更().読む(番号).下書き().期間().月度().値()).isEqualTo(2);
        assertThat(監査の読み取り.すべて(jdbcTemplate())).filteredOn(行 -> 行.contains("/変更/"))
                .containsExactly("sekinin/変更/成功/仕訳/" + 番号.値() + "/UPDATE");
    }

    @Test
    default void 版が古ければ競合にし_同じ内容の送り直しは_通す() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        仕訳の内容 直した内容 = 税込の売上("2027-04-11", 2_000);
        変更().直す(番号, 1, 直した内容, 経理);

        変更().直す(番号, 1, 直した内容, 経理);

        assertThat(変更().読む(番号).版()).isEqualTo(2);
        仕訳の内容 別の内容 = 税込の売上("2027-04-12", 3_000);
        下書きの変更 直す先 = 変更();
        assertThatThrownBy(() -> 直す先.直す(番号, 1, 別の内容, 経理))
                .isInstanceOf(更新の競合.class);
        assertThatThrownBy(() -> 直す先.削除する(番号, 1, 経理)).isInstanceOf(更新の競合.class);
        assertThat(変更().読む(番号).下書き().内容()).isEqualTo(直した内容);
    }

    @Test
    default void 使えない内容には直せず_元のまま残る() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));

        下書きの変更 直す先 = 変更();
        仕訳の内容 期間のない内容 = 税込の売上("2026-04-10", 1_000);

        assertThatThrownBy(() -> 直す先.直す(番号, 1, 期間のない内容, 経理))
                .isInstanceOf(起票日の誤り.class);

        assertThat(変更().読む(番号).版()).isEqualTo(1);
    }

    @Test
    default void 締めの申請中の月へ起票日を移すと_申請の後に回して断る() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        下書きの変更 直す先 = 変更();
        仕訳の内容 五月の内容 = 税込の売上("2027-05-20", 1_000);

        締めの割り込み.申請の後に回って断られる(jdbcTemplate(), 2,
                () -> 直す先.直す(番号, 1, 五月の内容, 経理), 起票日の誤り.class);

        assertThat(変更().読む(番号).版()).isEqualTo(1);
    }

    @Test
    default void 削除すると行が消え_消した内容が変更ログに残る() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));

        変更().削除する(番号, 1, 経理);

        assertThat(件数("仕訳")).isZero();
        assertThat(件数("仕訳貸借明細")).isZero();
        assertThat(監査の読み取り.すべて(jdbcTemplate())).contains("keiri/削除/成功/仕訳/" + 番号.値() + "/DELETE");
        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT(CAST("操作種別" AS VARCHAR), '/', CASE WHEN "操作後データ" IS NULL THEN '後なし' END,
                    '/', CASE WHEN CAST("操作前データ" AS VARCHAR) LIKE '%見本の売上%' THEN '前あり' END)
                FROM "変更ログ" WHERE "テーブル名" = '仕訳'""", String.class)).isEqualTo("DELETE/後なし/前あり");
        下書きの変更 消した後 = 変更();
        仕訳の内容 内容 = 税込の売上("2027-04-10", 1_000);
        assertThatThrownBy(() -> 消した後.削除する(番号, 1, 経理)).isInstanceOf(仕訳の不在.class);
        assertThatThrownBy(() -> 消した後.直す(番号, 1, 内容, 経理)).isInstanceOf(仕訳の不在.class);
    }

    @Test
    default void 確定した仕訳は直せず_削除できないが_複製の元にはできる() {
        仕訳の内容 内容 = 税込の売上("2027-04-10", 1_000);
        仕訳ID 番号 = 下書き(内容);
        確定().確定する(番号, 1, 新しい要求(), 経理);
        下書きの変更 確定後 = 変更();

        assertThatThrownBy(() -> 確定後.直す(番号, 2, 内容, 経理)).isInstanceOf(仕訳の確定済み.class);
        assertThatThrownBy(() -> 確定後.削除する(番号, 2, 経理)).isInstanceOf(仕訳の確定済み.class);
        assertThatThrownBy(() -> 確定後.読む(番号)).isInstanceOf(仕訳の確定済み.class);
        assertThat(変更().複製元(番号)).isEqualTo(内容);
    }

    /** 内容と版がずれると、ほかの人の修正を黙って上書きする。版を先に読めば、間の修正は競合になる。 */
    @Test
    default void 直している間に読んでも_内容は版より古くならない() throws Exception {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_001));
        try (ExecutorService 実行 = Executors.newSingleThreadExecutor()) {
            Future<?> 直す = 実行.submit(() -> IntStream.rangeClosed(1, 30)
                    .forEach(版 -> 変更().直す(番号, 版, 税込の売上("2027-04-10", 1_001 + 版), 経理)));
            while (!直す.isDone()) {
                版のある下書き 読んだ = 変更().読む(番号);
                assertThat(IntStream.rangeClosed(読んだ.版(), 31)
                        .mapToObj(版 -> 税込の売上("2027-04-10", 1_000 + 版)))
                        .contains(読んだ.下書き().内容());
            }
            直す.get();
        }
    }

    @Test
    default void 確かめた後に直された下書きは_古い版では確定しない() {
        仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
        変更().直す(番号, 1, 税込の売上("2027-04-10", 2_000), 経理);
        仕訳の確定 確定器 = 確定();
        確定要求ID 要求 = 新しい要求();

        assertThatThrownBy(() -> 確定器.確定する(番号, 1, 要求, 経理))
                .isInstanceOf(更新の競合.class).hasMessage("ほかの人が直しました。開き直して確かめてください。");
        assertThat(件数("月次勘定科目残高")).isZero();
        assertThat(確定().確定する(番号, 2, 要求, 経理).通し番号().値()).isEqualTo("J-2027-000001");
        // 確定できた要求の再送は、版を見ない。
        assertThat(確定().確定する(番号, 1, 要求, 経理).通し番号().値()).isEqualTo("J-2027-000001");
    }

    /** どちらが先でも一方だけが通り、残高は確定した明細と一致する。 */
    @Test
    default void 確定と修正が同時に届いても_残高は明細と一致する() throws InterruptedException {
        try (ExecutorService 実行 = Executors.newFixedThreadPool(2)) {
            for (int 件 : IntStream.range(0, 10).toArray()) {
                仕訳ID 番号 = 下書き(税込の売上("2027-04-10", 1_000));
                Callable<Object> 確定する = () -> 確定().確定する(番号, 1, 新しい要求(), 経理);
                Callable<Object> 直す = () -> 変更().直す(番号, 1, 税込の売上("2027-04-10", 5_000 + 件 * 10), 経理);
                List<Future<Object>> 結果 = 実行.invokeAll(List.of(確定する, 直す));
                assertThat(結果).filteredOn(一つ -> 一つ.state() == Future.State.SUCCESS).hasSize(1);
            }
        }

        assertThat(jdbcTemplate().queryForObject(
                "SELECT SUM(\"借方金額\") FROM \"月次勘定科目残高\"", Long.class))
                .isEqualTo(jdbcTemplate().queryForObject("""
                        SELECT SUM(m."仕訳金額") FROM "仕訳貸借明細" m JOIN "仕訳" j ON j."ID" = m."仕訳ID"
                        WHERE j."仕訳状態" = '確定' AND CAST(m."仕訳行貸借区分" AS VARCHAR) = '借方'""", Long.class));
    }

    private int 件数(String 表) {
        return Objects.requireNonNull(
                jdbcTemplate().queryForObject("SELECT COUNT(*) FROM \"" + 表 + "\"", Integer.class));
    }

    private 仕訳ID 下書き(仕訳の内容 内容) {
        return 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 内容, 経理).下書き().番号();
    }

    private static 確定要求ID 新しい要求() {
        return new 確定要求ID(UUID.randomUUID().toString());
    }

    @Test
    default void 下書きの区分は_直すと変わる() {
        仕訳ID 番号 = 保存().保存する(new 保存要求ID(UUID.randomUUID().toString()), 税込の売上("2027-04-30", 1_000), 経理)
                .下書き().番号();

        変更().直す(番号, 1, 税込の売上("2027-04-30", 1_000).決算整理にする(), 経理);

        assertThat(jdbcTemplate().queryForObject("""
                SELECT CONCAT_WS('/', "仕訳区分", "決算仕訳フラグ") FROM "仕訳\"""", String.class))
                .isEqualTo("決算整理/1");
        assertThat(変更().複製元(番号).決算整理()).isTrue();
    }

}
