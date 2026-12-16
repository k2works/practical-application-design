package com.example.salesmanagement.database;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.salesmanagement.security.domain.監査の絞り込み;
import com.example.salesmanagement.security.domain.監査ログの一覧;
import com.example.salesmanagement.security.domain.監査記録;
import com.example.salesmanagement.security.domain.監査記録リポジトリ;
import com.example.salesmanagement.security.domain.記録の結果;
import com.example.salesmanagement.shared.記録の対象;
import com.example.salesmanagement.shared.監査操作;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/** 本番と同じ PostgreSQL で、監査ログを期間・利用者・操作・対象で絞り込める（US-26）。 */
@Tag("postgres")
@SpringBootTest
class PostgresAuditQueryTest {

    private static final LocalDate 日 = LocalDate.of(2031, 5, 10);

    @Autowired
    private 監査記録リポジトリ 監査;

    @Autowired
    private JdbcTemplate jdbc;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = SalesDatabase.専用のDB("auditquery");
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.username", () -> SalesDatabase.APP_USER);
        registry.add("spring.datasource.password", () -> SalesDatabase.APP_PASSWORD);
    }

    @Test
    void 利用者と操作と対象で絞り込み_新しい順に返す() {
        String 利用者 = 利用者を用意する();
        記録する(利用者, 監査操作.閲覧, "顧客マスタ", "CT-1", 日.atTime(9, 0));
        記録する(利用者, 監査操作.閲覧, "顧客マスタ", "CT-2", 日.atTime(11, 0));
        記録する(利用者, 監査操作.登録, "顧客マスタ", "CT-3", 日.atTime(10, 0));
        記録する(利用者 + "x", 監査操作.閲覧, "顧客マスタ", "CT-4", 日.atTime(10, 30));

        assertThat(レコード(利用者の全部(利用者))).containsExactly("CT-2", "CT-3", "CT-1");
        assertThat(レコード(new 監査の絞り込み(日, 日, 利用者, 監査操作.閲覧, null, null, false))).containsExactly("CT-2", "CT-1");
        assertThat(レコード(new 監査の絞り込み(日, 日, 利用者, null, "顧客マスタ", "CT-3", false))).containsExactly("CT-3");
        assertThat(レコード(new 監査の絞り込み(日, 日, 利用者, null, "商品マスタ", null, false))).isEmpty();
    }

    @Test
    void 期間は開始の日の0時を含み_終了の翌日の0時を含まない() {
        String 利用者 = 利用者を用意する();
        記録する(利用者, 監査操作.閲覧, "顧客マスタ", "前日の終わり", 日.atStartOfDay().minusSeconds(1));
        記録する(利用者, 監査操作.閲覧, "顧客マスタ", "開始の0時", 日.atStartOfDay());
        記録する(利用者, 監査操作.閲覧, "顧客マスタ", "終了の終わり", 日.plusDays(1).atStartOfDay().minusSeconds(1));
        記録する(利用者, 監査操作.閲覧, "顧客マスタ", "翌日の0時", 日.plusDays(1).atStartOfDay());

        assertThat(レコード(利用者の全部(利用者))).containsExactly("終了の終わり", "開始の0時");
    }

    @Test
    void 結果と備考と対象と日時がそのまま読める() {
        String 利用者 = 利用者を用意する();
        jdbc.update("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"テーブル名\", \"レコードID\", \"操作日時\","
                + " \"備考\", \"作成者\", \"更新者\") VALUES (?, CAST('拒否' AS \"監査操作\"), '失敗', '店頭販売データ', 'R-1', ?,"
                + " '権限なし', 't', 't')", 利用者, 日.atTime(12, 34, 56));

        監査記録 記録 = 利用者の全部(利用者).見せる記録().findFirst().orElseThrow();

        assertThat(記録.結果()).isEqualTo(記録の結果.失敗);
        assertThat(記録.操作()).isEqualTo(監査操作.拒否);
        assertThat(記録.対象()).isEqualTo(new 記録の対象("店頭販売データ", "R-1"));
        assertThat(記録.日時()).isEqualTo(日.atTime(12, 34, 56));
        assertThat(記録.備考()).isEqualTo("権限なし");
        assertThat(記録.ログインID()).isEqualTo(利用者);
    }

    @Test
    void 件数が上限を超えても上限までを見せ_超えたと分かる() {
        String 利用者 = 利用者を用意する();
        jdbc.update("INSERT INTO \"監査ログデータ\" (\"ログインID\", \"操作\", \"結果\", \"テーブル名\", \"レコードID\", \"操作日時\","
                + " \"作成者\", \"更新者\") SELECT ?, CAST('閲覧' AS \"監査操作\"), '成功', '顧客マスタ', 'G-' || g,"
                + " TIMESTAMP '2031-05-10 00:00:00' + g * INTERVAL '1 second', 't', 't'"
                + " FROM generate_series(1, ?) g", 利用者, 監査ログの一覧.最大件数 + 1);

        監査ログの一覧 一覧 = 利用者の全部(利用者);

        assertThat(一覧.見せる記録().count()).isEqualTo(監査ログの一覧.最大件数);
        assertThat(一覧.上限を超えた()).isTrue();
        assertThat(一覧.見せる記録().findFirst().orElseThrow().対象().レコードID()).isEqualTo("G-" + (監査ログの一覧.最大件数 + 1));
    }

    @Test
    void 監査ログを開いた記録は既定で除き_含める指定か対象の表の指定で出す() {
        String 利用者 = 利用者を用意する();
        記録する(利用者, 監査操作.閲覧, "顧客マスタ", "CT-1", 日.atTime(9, 0));
        記録する(利用者, 監査操作.閲覧, "監査ログデータ", "2031-05-01〜2031-05-10", 日.atTime(10, 0));
        記録する(利用者, 監査操作.登録, "監査ログデータ", "X", 日.atTime(11, 0));

        assertThat(レコード(new 監査の絞り込み(日, 日, 利用者, null, null, null, false)))
                .containsExactly("X", "CT-1");
        assertThat(レコード(new 監査の絞り込み(日, 日, 利用者, null, null, null, true))).hasSize(3);
        assertThat(レコード(new 監査の絞り込み(日, 日, 利用者, null, "監査ログデータ", null, false))).hasSize(2);
    }

    @Test
    void 期間にある対象の表を重複なく並べる() {
        String 利用者 = 利用者を用意する();
        記録する(利用者, 監査操作.閲覧, "顧客マスタ", "CT-1", 日.atTime(9, 0));
        記録する(利用者, 監査操作.閲覧, "顧客マスタ", "CT-2", 日.atTime(10, 0));
        記録する(利用者, 監査操作.閲覧, "商品マスタ", "P-1", 日.atTime(11, 0));
        記録する(利用者, 監査操作.閲覧, "売上データ", "OLD", 日.minusDays(2).atTime(11, 0));

        assertThat(監査.対象の表(日, 日).名前()).contains("顧客マスタ", "商品マスタ").doesNotContain("売上データ")
                .doesNotHaveDuplicates();
    }

    private 監査ログの一覧 利用者の全部(String 利用者) {
        return 監査.絞り込む(new 監査の絞り込み(日, 日, 利用者, null, null, null, false));
    }

    private List<String> レコード(監査ログの一覧 一覧) {
        return 一覧.見せる記録().map(記録 -> 記録.対象().レコードID()).toList();
    }

    private List<String> レコード(監査の絞り込み 条件) {
        return レコード(監査.絞り込む(条件));
    }

    private String 利用者を用意する() {
        return "q-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private void 記録する(String 利用者, 監査操作 操作, String 表, String 行, LocalDateTime 日時) {
        監査.記録する(new 監査記録(利用者, 操作, 記録の結果.成功, new 記録の対象(表, 行), 日時, null));
    }
}
